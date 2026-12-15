package dev.isent;

import dev.isent.models.ListReceivedEmailsParams;
import dev.isent.models.Page;
import dev.isent.models.ReceivedEmail;
import dev.isent.models.ReceivedEmailDetail;
import java.util.concurrent.CompletableFuture;

/** Read incoming messages and download attachments. Get it from {@link IsentAsyncClient}. */
public final class ReceivedEmailServiceAsync {
  private final HttpCore core;
  private final ReceivedEmailAttachmentServiceAsync attachments;

  ReceivedEmailServiceAsync(HttpCore core) {
    this.core = core;
    this.attachments = new ReceivedEmailAttachmentServiceAsync(core);
  }

  /**
   * Attachment downloads.
   *
   * @return the service
   */
  public ReceivedEmailAttachmentServiceAsync attachments() {
    return attachments;
  }

  /**
   * One page of received emails, newest first, without their content. {@code GET /received-emails}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<ReceivedEmail>> list() {
    return list(null, null);
  }

  /**
   * One page of received emails, newest first, without their content. {@code GET /received-emails}.
   *
   * @param params filters, page size and cursor, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<ReceivedEmail>> list(ListReceivedEmailsParams params) {
    return list(params, null);
  }

  /**
   * One page of received emails, newest first, without their content. {@code GET /received-emails}.
   * The future fails with an {@link IsentException}.
   *
   * @param params filters, page size and cursor, or null
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<ReceivedEmail>> list(
      ListReceivedEmailsParams params, RequestOptions options) {
    return core.execute(Call.list("/received-emails", ReceivedEmail.class).query(params), options);
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AsyncAutoPager<ReceivedEmail> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AsyncAutoPager<ReceivedEmail> iterate(ListReceivedEmailsParams params) {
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
  public AsyncAutoPager<ReceivedEmail> iterate(
      ListReceivedEmailsParams params, RequestOptions options) {
    ListReceivedEmailsParams start =
        params == null ? ListReceivedEmailsParams.builder().build() : params;
    return new AsyncAutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        ReceivedEmail::id,
        start.after().orElse(null));
  }

  /**
   * An incoming email with parsed content, headers and attachment metadata. {@code GET
   * /received-emails/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<ReceivedEmailDetail> get(String id) {
    return get(id, null);
  }

  /**
   * An incoming email with parsed content, headers and attachment metadata. {@code GET
   * /received-emails/{id}}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<ReceivedEmailDetail> get(String id, RequestOptions options) {
    return core.execute(
        Call.get("/received-emails/" + Call.seg(id), ReceivedEmailDetail.class), options);
  }
}
