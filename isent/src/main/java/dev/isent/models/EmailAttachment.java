package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import java.util.Optional;

/** An attachment's metadata (the content is not returned). */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailAttachment {
  @JsonProperty("filename")
  private final String filename;

  @JsonProperty("contentType")
  private final String contentType;

  @JsonProperty("content_id")
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private final String contentId;

  @JsonProperty("size")
  private final long size;

  EmailAttachment(String filename, String contentType, Long size) {
    this(filename, contentType, size, null);
  }

  @JsonCreator
  EmailAttachment(
      @JsonProperty("filename") String filename,
      @JsonProperty("contentType") String contentType,
      @JsonProperty("size") Long size,
      @JsonProperty("content_id") String contentId) {
    this.filename = filename;
    this.contentType = contentType;
    this.contentId = contentId;
    this.size = size == null ? 0L : size;
  }

  /**
   * The filename.
   *
   * @return the value
   */
  public String filename() {
    return filename;
  }

  /**
   * MIME type.
   *
   * @return the value
   */
  public String contentType() {
    return contentType;
  }

  /** The bare inline content ID, if supplied when sending. */
  public Optional<String> contentId() {
    return Optional.ofNullable(contentId);
  }

  /**
   * Bytes.
   *
   * @return the value
   */
  public long size() {
    return size;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EmailAttachment that = (EmailAttachment) o;
    return Objects.equals(filename, that.filename)
        && Objects.equals(contentType, that.contentType)
        && Objects.equals(contentId, that.contentId)
        && size == that.size;
  }

  @Override
  public int hashCode() {
    return Objects.hash(filename, contentType, size, contentId);
  }

  @Override
  public String toString() {
    return "EmailAttachment{filename="
        + filename
        + ", contentType="
        + contentType
        + (contentId == null ? "" : ", contentId=" + contentId)
        + ", size="
        + size
        + "}";
  }
}
