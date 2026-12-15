package dev.isent;

/** Download an attachment from a received email. */
public final class ReceivedEmailAttachmentService {
  private final ReceivedEmailAttachmentServiceAsync async;

  ReceivedEmailAttachmentService(ReceivedEmailAttachmentServiceAsync async) {
    this.async = async;
  }

  /** Download the bytes for an available attachment on this message. */
  public AttachmentDownload download(String emailId, String attachmentId) {
    return download(emailId, attachmentId, null);
  }

  /**
   * Download the bytes for an available attachment on this message.
   *
   * @param emailId the received email id
   * @param attachmentId the attachment id from the message detail
   * @param options per-call options, or null
   * @return the attachment and response metadata
   */
  public AttachmentDownload download(String emailId, String attachmentId, RequestOptions options) {
    return HttpCore.await(async.download(emailId, attachmentId, options));
  }
}
