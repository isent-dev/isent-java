package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JavaType;
import dev.isent.internal.Json;
import dev.isent.models.Contact;
import dev.isent.models.Page;
import dev.isent.models.SendEmailParams;
import java.lang.ref.WeakReference;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Failures inside completion callbacks reach the caller, and long async walks stay small. */
class AsyncChainsTest {
  private static IsentException failure(CompletableFuture<?> future) throws Exception {
    try {
      future.get(5, TimeUnit.SECONDS);
    } catch (ExecutionException e) {
      return (IsentException) e.getCause();
    }
    throw new AssertionError("the future succeeded");
  }

  @Test
  void aDownloadWithoutAFilenameFailsAtOnceAsInvalidAttachment() throws Exception {
    try (StubServer server = new StubServer()) {
      server.fallback(r -> new StubServer.Response(200, "body"));
      CompletableFuture<?> send =
          server
              .client()
              .async()
              .emails()
              .send(
                  SendEmailParams.builder()
                      .to("a@example.com")
                      .text("x")
                      .attachment(Attachment.fromUrl(server.url() + "/"))
                      .build(),
                  RequestOptions.builder().timeout(Duration.ofSeconds(30)).build());
      IsentException error = failure(send);
      assertThat(error.name()).isEqualTo("invalid_attachment");
      assertThat(error.getMessage()).contains("filename");
      assertThat(server.requests).hasSize(1); // the download; nothing was sent
    }
  }

  @Test
  void aFailingRetryDelayEndsTheCall() throws Exception {
    try (StubServer server = new StubServer()) {
      server.fallback(r -> json(503, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
      IsentClient client =
          server
              .clientBuilder(new ArrayList<>())
              .delayer(
                  millis -> CompletableFuture.failedFuture(new IllegalStateException("no timer")))
              .build();
      CompletableFuture<?> call = client.async().domains().list();
      try {
        call.get(5, TimeUnit.SECONDS);
        throw new AssertionError("the call succeeded");
      } catch (ExecutionException e) {
        assertThat(e.getCause()).isInstanceOf(IllegalStateException.class).hasMessage("no timer");
      }
    }
  }

  @Test
  void aCallbackThatThrowsFailsTheCallInsteadOfHanging() throws Exception {
    try (StubServer server = new StubServer()) {
      server.fallback(r -> json(503, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
      IsentClient client =
          server
              .clientBuilder(new ArrayList<>())
              .delayer(millis -> {
                throw new IllegalStateException("delayer broke");
              })
              .build();
      CompletableFuture<?> call = client.async().domains().list();
      try {
        call.get(5, TimeUnit.SECONDS);
        throw new AssertionError("the call succeeded");
      } catch (ExecutionException e) {
        assertThat(e.getCause()).hasMessage("delayer broke");
      }
    }
  }

  private static final JavaType PAGE =
      Json.mapper().getTypeFactory().constructParametricType(Page.class, Contact.class);

  private static Page<Contact> page(int n, boolean more) {
    try {
      return Json.mapper()
          .readValue(
              "{\"object\":\"list\",\"has_more\":" + more + ",\"data\":[{\"id\":\"c_" + n + "\"}]}",
              PAGE);
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  void earlierPagesAreNotHeldWhileTheWalkGoesOn() throws Exception {
    BlockingQueue<CompletableFuture<Page<Contact>>> requested = new LinkedBlockingQueue<>();
    AsyncAutoPager<Contact> pager =
        new AsyncAutoPager<>(
            cursor -> {
              CompletableFuture<Page<Contact>> future = new CompletableFuture<>();
              requested.add(future);
              return future;
            },
            Contact::id,
            null);
    AtomicInteger seen = new AtomicInteger();
    CompletableFuture<Void> done = pager.forEach(c -> seen.incrementAndGet());
    List<WeakReference<Object>> early = new ArrayList<>();
    for (int i = 0; i < 300; i++) {
      CompletableFuture<Page<Contact>> future = requested.poll(5, TimeUnit.SECONDS);
      assertThat(future).isNotNull();
      Page<Contact> page = page(i, true);
      if (i < 100) {
        early.add(new WeakReference<>(future));
        early.add(new WeakReference<>(page));
      }
      future.complete(page);
      // Only the iteration's own cancellation hook is registered on it, however many pages.
      assertThat(done.getNumberOfDependents()).isLessThanOrEqualTo(1);
    }
    assertThat(seen.get()).isEqualTo(300);
    for (int i = 0; i < 50 && early.stream().anyMatch(ref -> ref.get() != null); i++) {
      System.gc();
      Thread.sleep(20);
    }
    assertThat(early).allMatch(ref -> ref.get() == null);

    CompletableFuture<Page<Contact>> inFlight = requested.poll(5, TimeUnit.SECONDS);
    done.cancel(true);
    assertThat(inFlight).isCancelled();
  }

  @Test
  void manyPagesThatAreAlreadyCompleteDoNotOverflowTheStack() throws Exception {
    int pages = 20_000;
    AsyncAutoPager<Contact> pager =
        new AsyncAutoPager<>(
            cursor -> {
              int n = cursor == null ? 0 : Integer.parseInt(cursor.substring(2)) + 1;
              return CompletableFuture.completedFuture(page(n, n < pages - 1));
            },
            Contact::id,
            null);
    AtomicInteger seen = new AtomicInteger();
    pager.forEach(c -> seen.incrementAndGet()).get(30, TimeUnit.SECONDS);
    assertThat(seen.get()).isEqualTo(pages);
  }

  @Test
  void aFetchThatThrowsOrAnActionThatThrowsFailsTheWalk() throws Exception {
    AsyncAutoPager<Contact> broken =
        new AsyncAutoPager<>(
            cursor -> {
              throw new IllegalStateException("no fetch");
            },
            Contact::id,
            null);
    assertThat(broken.forEach(c -> {})).isCompletedExceptionally();
    AsyncAutoPager<Contact> pager =
        new AsyncAutoPager<>(
            cursor -> CompletableFuture.completedFuture(page(0, true)), Contact::id, null);
    CompletableFuture<Void> done =
        pager.forEach(c -> {
          throw new IllegalArgumentException("bad item");
        });
    assertThat(done).isCompletedExceptionally();
  }
}
