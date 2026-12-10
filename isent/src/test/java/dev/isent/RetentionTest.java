package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.isent.models.SendEmailParams;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.ServerSocket;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Every timeout and delay the SDK schedules lets go of what it guards as soon as that completes:
 * nothing waits for the (60 s) deadline before it can be collected.
 */
class RetentionTest {
  private static final Duration LONG = Duration.ofSeconds(60);
  private static final byte[] PAYLOAD = new byte[1 << 20];

  /**
   * Collects garbage until {@code ref} clears, for at most about 2 s (the timers here run 60 s).
   */
  private static void assertCollectable(WeakReference<?> ref) throws InterruptedException {
    for (int i = 0; i < 100 && ref.get() != null; i++) {
      System.gc();
      Thread.sleep(20);
    }
    assertThat(ref.get()).as("still reachable").isNull();
  }

  /** Timers queued before the test (other tests' calls may still have some running). */
  private int base;

  @org.junit.jupiter.api.BeforeEach
  void countTimers() {
    base = Timers.pending();
  }

  private void assertNoTimerLeft() throws InterruptedException {
    for (int i = 0; i < 100 && Timers.pending() > base; i++) {
      Thread.sleep(20);
    }
    assertThat(Timers.pending()).isLessThanOrEqualTo(base);
  }

  @Test
  void aTimeoutLetsGoOfItsFutureHoweverItCompletes() throws Exception {
    List<java.util.function.Consumer<CompletableFuture<Object>>> endings = new ArrayList<>();
    endings.add(f -> f.complete(new byte[1 << 20]));
    endings.add(f -> f.completeExceptionally(new IllegalStateException("failed")));
    endings.add(f -> f.cancel(false));
    for (java.util.function.Consumer<CompletableFuture<Object>> ending : endings) {
      CompletableFuture<Object> future =
          Timers.expire(new CompletableFuture<>(), LONG.toMillis(), IllegalStateException::new);
      assertThat(Timers.pending()).isEqualTo(base + 1);
      WeakReference<Object> ref = new WeakReference<>(future);
      ending.accept(future);
      future = null;
      assertCollectable(ref);
      assertNoTimerLeft();
    }
    CompletableFuture<Void> delay = Timers.delay(LONG.toMillis());
    WeakReference<Object> ref = new WeakReference<>(delay);
    delay.cancel(false);
    delay = null;
    assertCollectable(ref);
    assertNoTimerLeft();
  }

  @Test
  void aTimeoutStillFires() throws Exception {
    CompletableFuture<Object> future =
        Timers.expire(new CompletableFuture<>(), 10, () -> new IllegalStateException("late"));
    assertThatThrownBy(() -> future.get(5, TimeUnit.SECONDS)).hasMessageContaining("late");
    assertThat(Timers.delay(10).get(5, TimeUnit.SECONDS)).isNull();
    assertNoTimerLeft();
  }

  @Test
  void aReadAttachmentIsNotHeldUntilItsDeadline(@TempDir Path dir) throws Exception {
    Path file = Files.write(dir.resolve("report.pdf"), PAYLOAD);
    Attachment read = Attachment.fromPath(file).resolve(HttpClient.newHttpClient(), LONG).get();
    WeakReference<Attachment> ref = new WeakReference<>(read);
    read = null;
    assertCollectable(ref);
    assertNoTimerLeft();

    CompletableFuture<Attachment> missing =
        Attachment.fromPath(dir.resolve("missing.pdf")).resolve(HttpClient.newHttpClient(), LONG);
    assertThatThrownBy(() -> missing.get(5, TimeUnit.SECONDS)).hasMessageContaining("missing");
    assertNoTimerLeft();
  }

  @Test
  void aDownloadedAttachmentIsNotHeldUntilItsDeadline() throws Exception {
    try (StubServer server = new StubServer()) {
      server.fallback(r ->
          r.path.endsWith("/report.pdf")
              ? new StubServer.Response(200, PAYLOAD)
              : new StubServer.Response(404, "gone"));
      Attachment downloaded =
          Attachment.fromUrl(server.url() + "/report.pdf")
              .resolve(HttpClient.newHttpClient(), LONG)
              .get();
      WeakReference<Attachment> ref = new WeakReference<>(downloaded);
      downloaded = null;
      assertCollectable(ref);
      assertNoTimerLeft();

      CompletableFuture<Attachment> gone =
          Attachment.fromUrl(server.url() + "/gone.pdf").resolve(HttpClient.newHttpClient(), LONG);
      assertThatThrownBy(() -> gone.get(5, TimeUnit.SECONDS)).hasMessageContaining("404");
      assertNoTimerLeft();
    }
  }

  @Test
  void anAnsweredCallIsNotHeldUntilItsDeadline() throws Exception {
    try (StubServer server = new StubServer()) {
      server.fallback(r -> json(200, "{\"object\":\"list\",\"has_more\":false,\"data\":[]}"));
      Recording http = new Recording();
      IsentClient client =
          server.clientBuilder(new ArrayList<>()).httpClient(http).timeout(LONG).build();
      client.async().domains().list().get(5, TimeUnit.SECONDS);
      WeakReference<Object> response = http.responses.get(0);
      http.responses.clear();
      assertCollectable(response);
      assertNoTimerLeft();
    }
  }

  @Test
  void aFailedCallLeavesNoTimer() throws Exception {
    int port;
    try (ServerSocket socket = new ServerSocket(0)) {
      port = socket.getLocalPort();
    }
    Recording http = new Recording();
    IsentClient client =
        IsentClient.builder()
            .apiKey("is_test_key")
            .baseUrl("http://127.0.0.1:" + port + "/v1")
            .environment(name -> null)
            .httpClient(http)
            .timeout(LONG)
            .maxRetries(0)
            .build();
    CompletableFuture<?> call = client.async().domains().list();
    assertThatThrownBy(() -> call.get(5, TimeUnit.SECONDS))
        .cause()
        .isInstanceOfSatisfying(
            IsentException.class, e -> assertThat(e.name()).isEqualTo("network_error"));
    WeakReference<Object> request = http.requests.get(0);
    http.requests.clear();
    assertCollectable(request);
    assertNoTimerLeft();
  }

  @Test
  void aCallCancelledDuringARetryDelayIsNotHeldUntilTheDelayEnds() throws Exception {
    try (StubServer server = new StubServer()) {
      server.fallback(r ->
          json(503, "{\"name\":\"internal_server_error\",\"message\":\"x\"}")
              .header("retry-after", "30"));
      Recording http = new Recording();
      IsentClient client =
          server
              .clientBuilder(new ArrayList<>())
              .delayer(HttpCore.REAL_DELAY)
              .httpClient(http)
              .timeout(LONG)
              .build();
      CompletableFuture<?> send =
          client
              .async()
              .emails()
              .send(
                  SendEmailParams.builder()
                      .to("a@example.com")
                      .text("x")
                      .attachment(Attachment.fromBytes("report.pdf", PAYLOAD))
                      .build());
      // Wait for the 30 s retry delay to be scheduled.
      for (int i = 0; i < 250 && (server.requests.isEmpty() || Timers.pending() <= base); i++) {
        Thread.sleep(20);
      }
      assertThat(server.requests).hasSize(1);
      assertThat(Timers.pending()).isEqualTo(base + 1);
      send.cancel(true);
      assertNoTimerLeft();
      WeakReference<Object> request = http.requests.get(0);
      http.requests.clear();
      assertCollectable(request);
    }
  }

  /** The JDK client, remembering (weakly) every request it sent and response it got. */
  private static final class Recording extends HttpClient {
    final HttpClient delegate = HttpClient.newHttpClient();
    final List<WeakReference<Object>> requests = new CopyOnWriteArrayList<>();
    final List<WeakReference<Object>> responses = new CopyOnWriteArrayList<>();

    @Override
    public <T> CompletableFuture<HttpResponse<T>> sendAsync(
        HttpRequest request, HttpResponse.BodyHandler<T> handler) {
      requests.add(new WeakReference<>(request));
      return delegate
          .sendAsync(request, handler)
          .thenApply(response -> {
            responses.add(new WeakReference<>(response));
            return response;
          });
    }

    @Override
    public <T> CompletableFuture<HttpResponse<T>> sendAsync(
        HttpRequest request,
        HttpResponse.BodyHandler<T> handler,
        HttpResponse.PushPromiseHandler<T> push) {
      return sendAsync(request, handler);
    }

    @Override
    public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler)
        throws IOException, InterruptedException {
      requests.add(new WeakReference<>(request));
      return delegate.send(request, handler);
    }

    @Override
    public Optional<CookieHandler> cookieHandler() {
      return delegate.cookieHandler();
    }

    @Override
    public Optional<Duration> connectTimeout() {
      return delegate.connectTimeout();
    }

    @Override
    public Redirect followRedirects() {
      return delegate.followRedirects();
    }

    @Override
    public Optional<ProxySelector> proxy() {
      return delegate.proxy();
    }

    @Override
    public SSLContext sslContext() {
      return delegate.sslContext();
    }

    @Override
    public SSLParameters sslParameters() {
      return delegate.sslParameters();
    }

    @Override
    public Optional<Authenticator> authenticator() {
      return delegate.authenticator();
    }

    @Override
    public Version version() {
      return delegate.version();
    }

    @Override
    public Optional<Executor> executor() {
      return delegate.executor();
    }
  }
}
