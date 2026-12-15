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
import java.util.List;

/** Send, schedule, retrieve and cancel email. Get it from {@link IsentClient}. */
public final class EmailService {
  private final EmailServiceAsync async;

  EmailService(EmailServiceAsync async) {
    this.async = async;
  }

  /**
   * Sends one email now, or at {@code scheduledAt}. Idempotent: an Idempotency-Key (UUID v7) is
   * sent for you unless the call sets one, and the same key is reused on retries. Attachments from
   * files, streams and URLs are read first, within the call's timeout. {@code POST /emails}.
   *
   * @param params the email
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SendEmailResponse send(SendEmailParams params) {
    return send(params, null);
  }

  /**
   * Sends one email now, or at {@code scheduledAt}. Idempotent: an Idempotency-Key (UUID v7) is
   * sent for you unless the call sets one, and the same key is reused on retries. Attachments from
   * files, streams and URLs are read first, within the call's timeout. {@code POST /emails}.
   *
   * @param params the email
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SendEmailResponse send(SendEmailParams params, RequestOptions options) {
    return HttpCore.await(async.send(params, options));
  }

  /** Preview an email and a simulated webhook using a test-mode key, without sending. */
  public SandboxEmail simulate(SimulateEmailParams params) {
    return simulate(params, null);
  }

  /**
   * Preview an email and a simulated webhook without delivery. {@code POST /sandbox/emails}. The
   * test-mode key must have no domain restriction.
   *
   * @param params the sender, recipients, content and event
   * @param options per-call options, or null
   * @return the rendered email and unsigned event
   */
  public SandboxEmail simulate(SimulateEmailParams params, RequestOptions options) {
    return HttpCore.await(async.simulate(params, options));
  }

  /**
   * Sends 1 to 100 emails in one request, validated together: if one is invalid, none is sent. The
   * ids come back in request order. No attachments or scheduling: send those one by one.
   * Idempotent, like {@link #send}. {@code POST /emails/batch}.
   *
   * @param emails the emails
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SendBatchResponse batch(List<BatchEmailParams> emails) {
    return batch(emails, null);
  }

  /**
   * Sends 1 to 100 emails in one request, validated together: if one is invalid, none is sent. The
   * ids come back in request order. No attachments or scheduling: send those one by one.
   * Idempotent, like {@link #send}. {@code POST /emails/batch}.
   *
   * @param emails the emails
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SendBatchResponse batch(List<BatchEmailParams> emails, RequestOptions options) {
    return HttpCore.await(async.batch(emails, options));
  }

  /**
   * One page of sent emails, newest first, without their content. {@code GET /emails}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Email> list() {
    return list(null, null);
  }

  /**
   * One page of sent emails, newest first, without their content. {@code GET /emails}.
   *
   * @param params the page size and cursor, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Email> list(ListParams params) {
    return list(params, null);
  }

  /**
   * One page of sent emails, newest first, without their content. {@code GET /emails}.
   *
   * @param params the page size and cursor, or null
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Email> list(ListParams params, RequestOptions options) {
    return HttpCore.await(async.list(params, options));
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AutoPager<Email> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AutoPager<Email> iterate(ListParams params) {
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
  public AutoPager<Email> iterate(ListParams params, RequestOptions options) {
    ListParams start = params == null ? ListParams.builder().build() : params;
    return new AutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Email::id,
        start.after().orElse(null));
  }

  /**
   * An email with its content and delivery events. {@code GET /emails/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public EmailDetail get(String id) {
    return get(id, null);
  }

  /**
   * An email with its content and delivery events. {@code GET /emails/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public EmailDetail get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }

  /**
   * Reschedules a scheduled email. {@code PATCH /emails/{id}}.
   *
   * @param id the id
   * @param params the new time
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Email update(String id, UpdateEmailParams params) {
    return update(id, params, null);
  }

  /**
   * Reschedules a scheduled email. {@code PATCH /emails/{id}}.
   *
   * @param id the id
   * @param params the new time
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Email update(String id, UpdateEmailParams params, RequestOptions options) {
    return HttpCore.await(async.update(id, params, options));
  }

  /**
   * Cancels a scheduled email. {@code POST /emails/{id}/cancel}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Email cancel(String id) {
    return cancel(id, null);
  }

  /**
   * Cancels a scheduled email. {@code POST /emails/{id}/cancel}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Email cancel(String id, RequestOptions options) {
    return HttpCore.await(async.cancel(id, options));
  }
}
