package dev.isent;

import java.util.concurrent.CompletableFuture;

/** Download an attachment from a received email. */
public final class ReceivedEmailAttachmentServiceAsync {
  private final HttpCore core;

  ReceivedEmailAttachmentServiceAsync(HttpCore core) {
    this.core = core;
  }

  /** Download the bytes for an available attachment on this message. */
  public CompletableFuture<AttachmentDownload> download(String emailId, String attachmentId) {
    return download(emailId, attachmentId, null);
  }

  /**
   * Download the bytes for an available attachment on this message.
   *
   * @param emailId the received email id
   * @param attachmentId the attachment id from the message detail
   * @param options per-call options, or null
   * @return a future of the attachment and response metadata
   */
  public CompletableFuture<AttachmentDownload> download(
      String emailId, String attachmentId, RequestOptions options) {
    return core.execute(
        Call.download(
            "/received-emails/" + Call.seg(emailId) + "/attachments/" + Call.seg(attachmentId)),
        options);
  }
}
