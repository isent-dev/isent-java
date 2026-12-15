package dev.isent;

import dev.isent.models.ListReceivedEmailsParams;
import dev.isent.models.Page;
import dev.isent.models.ReceivedEmail;
import dev.isent.models.ReceivedEmailDetail;

/** Read incoming messages and download attachments. Get it from {@link IsentClient}. */
public final class ReceivedEmailService {
  private final ReceivedEmailServiceAsync async;
  private final ReceivedEmailAttachmentService attachments;

  ReceivedEmailService(ReceivedEmailServiceAsync async) {
    this.async = async;
    this.attachments = new ReceivedEmailAttachmentService(async.attachments());
  }

  /**
   * Attachment downloads.
   *
   * @return the service
   */
  public ReceivedEmailAttachmentService attachments() {
    return attachments;
  }

  /**
   * One page of received emails, newest first, without their content. {@code GET /received-emails}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ReceivedEmail> list() {
    return list(null, null);
  }

  /**
   * One page of received emails, newest first, without their content. {@code GET /received-emails}.
   *
   * @param params filters, page size and cursor, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ReceivedEmail> list(ListReceivedEmailsParams params) {
    return list(params, null);
  }

  /**
   * One page of received emails, newest first, without their content. {@code GET /received-emails}.
   *
   * @param params filters, page size and cursor, or null
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ReceivedEmail> list(ListReceivedEmailsParams params, RequestOptions options) {
    return HttpCore.await(async.list(params, options));
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AutoPager<ReceivedEmail> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AutoPager<ReceivedEmail> iterate(ListReceivedEmailsParams params) {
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
  public AutoPager<ReceivedEmail> iterate(ListReceivedEmailsParams params, RequestOptions options) {
    ListReceivedEmailsParams start =
        params == null ? ListReceivedEmailsParams.builder().build() : params;
    return new AutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        ReceivedEmail::id,
        start.after().orElse(null));
  }

  /**
   * An incoming email with parsed content, headers and attachment metadata. {@code GET
   * /received-emails/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public ReceivedEmailDetail get(String id) {
    return get(id, null);
  }

  /**
   * An incoming email with parsed content, headers and attachment metadata. {@code GET
   * /received-emails/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public ReceivedEmailDetail get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }
}
