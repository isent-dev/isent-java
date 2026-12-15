package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import java.util.Optional;

/** Metadata for an incoming attachment. Only available attachments can be downloaded. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ReceivedEmailAttachment {
  @JsonProperty("id")
  private final String id;

  @JsonProperty("filename")
  private final String filename;

  @JsonProperty("content_type")
  private final String contentType;

  @JsonProperty("size")
  private final long size;

  @JsonProperty("content_id")
  private final String contentId;

  @JsonProperty("disposition")
  private final AttachmentDisposition disposition;

  @JsonProperty("available")
  private final boolean available;

  @JsonCreator
  ReceivedEmailAttachment(
      @JsonProperty("id") String id,
      @JsonProperty("filename") String filename,
      @JsonProperty("content_type") String contentType,
      @JsonProperty("size") Long size,
      @JsonProperty("content_id") String contentId,
      @JsonProperty("disposition") AttachmentDisposition disposition,
      @JsonProperty("available") Boolean available) {
    this.id = id;
    this.filename = filename;
    this.contentType = contentType;
    this.size = size == null ? 0L : size;
    this.contentId = contentId;
    this.disposition = disposition;
    this.available = Boolean.TRUE.equals(available);
  }

  public Optional<String> id() {
    return Optional.ofNullable(id);
  }

  public String filename() {
    return filename;
  }

  public String contentType() {
    return contentType;
  }

  /** Size in bytes. */
  public long size() {
    return size;
  }

  public Optional<String> contentId() {
    return Optional.ofNullable(contentId);
  }

  public Optional<AttachmentDisposition> disposition() {
    return Optional.ofNullable(disposition);
  }

  /** Whether the attachment can be downloaded. */
  public boolean available() {
    return available;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReceivedEmailAttachment that = (ReceivedEmailAttachment) o;
    return Objects.equals(id, that.id)
        && Objects.equals(filename, that.filename)
        && Objects.equals(contentType, that.contentType)
        && size == that.size
        && Objects.equals(contentId, that.contentId)
        && Objects.equals(disposition, that.disposition)
        && available == that.available;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, filename, contentType, size, contentId, disposition, available);
  }

  @Override
  public String toString() {
    return "ReceivedEmailAttachment{size=" + size + ", available=" + available + "}";
  }
}
