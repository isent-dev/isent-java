package dev.isent;

/**
 * The complete binary response for an incoming attachment. Use {@link #responseInfo()} for the
 * Content-Disposition and other response headers. Treat filenames and bytes as untrusted input.
 */
public final class AttachmentDownload extends IsentObject {
  private final byte[] bytes;

  AttachmentDownload(byte[] bytes) {
    this.bytes = bytes;
  }

  /** A copy of the attachment bytes, with no text decoding or base64 conversion. */
  public byte[] bytes() {
    return bytes.clone();
  }
}
