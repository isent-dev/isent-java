package dev.isent;

import dev.isent.models.BatchEmailParams;
import dev.isent.models.Email;
import dev.isent.models.EmailDetail;
import dev.isent.models.ListParams;
import dev.isent.models.Page;
import dev.isent.models.SandboxEmail;
import dev.isent.models.SendBatchResponse;
import dev.isent.models.SendEmailParams;
import dev.isent.models.SendEmailResponse;
import dev.isent.models.SimulateEmailParams;
import dev.isent.models.UpdateEmailParams;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Send, schedule, retrieve and cancel email. Every method returns a {@link CompletableFuture}. Get
 * it from {@link IsentAsyncClient}.
 */
@SuppressWarnings("FutureReturnValueIgnored")
public final class EmailServiceAsync {
  private final HttpCore core;

  EmailServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Sends one email now, or at {@code scheduledAt}. Idempotent: an Idempotency-Key (UUID v7) is
   * sent for you unless the call sets one, and the same key is reused on retries. Attachments from
   * files, streams and URLs are read first, within the call's timeout. {@code POST /emails}.
   *
   * @param params the email
   * @return a future of the result
   */
  public CompletableFuture<SendEmailResponse> send(SendEmailParams params) {
    return send(params, null);
  }

  /**
   * Sends one email now, or at {@code scheduledAt}. Idempotent: an Idempotency-Key (UUID v7) is
   * sent for you unless the call sets one, and the same key is reused on retries. Attachments from
   * files, streams and URLs are read first, within the call's timeout. {@code POST /emails}. The
   * future fails with an {@link IsentException}.
   *
   * @param params the email
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<SendEmailResponse> send(SendEmailParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.post("/emails", SendEmailResponse.class)
            .body(params)
            .idempotent()
            .prepare((http, timeout) -> resolve(params, http, timeout)),
        options);
  }

  /** Preview an email and a simulated webhook using a test-mode key, without sending. */
  public CompletableFuture<SandboxEmail> simulate(SimulateEmailParams params) {
    return simulate(params, null);
  }

  /**
   * Preview an email and a simulated webhook without delivery. {@code POST /sandbox/emails}. The
   * test-mode key must have no domain restriction.
   *
   * @param params the sender, recipients, content and event
   * @param options per-call options, or null
   * @return a future of the rendered email and unsigned event
   */
  public CompletableFuture<SandboxEmail> simulate(
      SimulateEmailParams params, RequestOptions options) {
    return core.execute(Call.post("/sandbox/emails", SandboxEmail.class).body(params), options);
  }

  /**
   * Sends 1 to 100 emails in one request, validated together: if one is invalid, none is sent. The
   * ids come back in request order. No attachments or scheduling: send those one by one.
   * Idempotent, like {@link #send}. {@code POST /emails/batch}.
   *
   * @param emails the emails
   * @return a future of the result
   */
  public CompletableFuture<SendBatchResponse> batch(List<BatchEmailParams> emails) {
    return batch(emails, null);
  }

  /**
   * Sends 1 to 100 emails in one request, validated together: if one is invalid, none is sent. The
   * ids come back in request order. No attachments or scheduling: send those one by one.
   * Idempotent, like {@link #send}. {@code POST /emails/batch}. The future fails with an {@link
   * IsentException}.
   *
   * @param emails the emails
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<SendBatchResponse> batch(
      List<BatchEmailParams> emails, RequestOptions options) {
    Objects.requireNonNull(emails, "emails");
    for (BatchEmailParams email : emails) {
      Objects.requireNonNull(email, "emails contains null");
    }
    return core.execute(
        Call.post("/emails/batch", SendBatchResponse.class).body(emails).idempotent(), options);
  }

  /**
   * One page of sent emails, newest first, without their content. {@code GET /emails}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Email>> list() {
    return list(null, null);
  }

  /**
   * One page of sent emails, newest first, without their content. {@code GET /emails}.
   *
   * @param params the page size and cursor, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Email>> list(ListParams params) {
    return list(params, null);
  }

  /**
   * One page of sent emails, newest first, without their content. {@code GET /emails}. The future
   * fails with an {@link IsentException}.
   *
   * @param params the page size and cursor, or null
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Email>> list(ListParams params, RequestOptions options) {
    return core.execute(Call.list("/emails", Email.class).query(params), options);
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AsyncAutoPager<Email> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AsyncAutoPager<Email> iterate(ListParams params) {
    return iterate(params, null);
  }

  /**
   * Every matching item from {@code params.after()} on, fetched page by page as you go; the other
   * parameters (filters, page size) are kept on every page.
   *
   * @param params filters, page size and where to start, or null
   * @param options per-call options for every page, or null
   * @return the items
   */
  public AsyncAutoPager<Email> iterate(ListParams params, RequestOptions options) {
    ListParams start = params == null ? ListParams.builder().build() : params;
    return new AsyncAutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Email::id,
        start.after().orElse(null));
  }

  /**
   * An email with its content and delivery events. {@code GET /emails/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<EmailDetail> get(String id) {
    return get(id, null);
  }

  /**
   * An email with its content and delivery events. {@code GET /emails/{id}}. The future fails with
   * an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<EmailDetail> get(String id, RequestOptions options) {
    return core.execute(Call.get("/emails/" + Call.seg(id), EmailDetail.class), options);
  }

  /**
   * Reschedules a scheduled email. {@code PATCH /emails/{id}}.
   *
   * @param id the id
   * @param params the new time
   * @return a future of the result
   */
  public CompletableFuture<Email> update(String id, UpdateEmailParams params) {
    return update(id, params, null);
  }

  /**
   * Reschedules a scheduled email. {@code PATCH /emails/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param params the new time
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Email> update(
      String id, UpdateEmailParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.patch("/emails/" + Call.seg(id), Email.class).body(params), options);
  }

  /**
   * Cancels a scheduled email. {@code POST /emails/{id}/cancel}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Email> cancel(String id) {
    return cancel(id, null);
  }

  /**
   * Cancels a scheduled email. {@code POST /emails/{id}/cancel}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Email> cancel(String id, RequestOptions options) {
    return core.execute(Call.post("/emails/" + Call.seg(id) + "/cancel", Email.class), options);
  }

  /** The email with its attachments read; cancelling the result cancels the reads. */
  static CompletableFuture<SendEmailParams> resolve(
      SendEmailParams params, HttpClient http, Duration timeout) {
    List<Attachment> attachments = params.attachments();
    if (attachments.isEmpty()) {
      return CompletableFuture.completedFuture(params);
    }
    CompletableFuture<List<Attachment>> reads = Attachment.resolveAll(attachments, http, timeout);
    return cancelling(reads.thenApply(read -> params.toBuilder().attachments(read).build()), reads);
  }

  private static <T> CompletableFuture<T> cancelling(
      CompletableFuture<T> derived, CompletableFuture<?> source) {
    derived.whenComplete((value, error) -> {
      if (derived.isCancelled()) {
        source.cancel(true);
      }
    });
    return derived;
  }
}
