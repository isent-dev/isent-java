package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/** An attachment's metadata (the content is not returned). */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailAttachment {
  @JsonProperty("filename")
  private final String filename;

  @JsonProperty("contentType")
  private final String contentType;

  @JsonProperty("size")
  private final long size;

  @JsonCreator
  EmailAttachment(
      @JsonProperty("filename") String filename,
      @JsonProperty("contentType") String contentType,
      @JsonProperty("size") Long size) {
    this.filename = filename;
    this.contentType = contentType;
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
        && size == that.size;
  }

  @Override
  public int hashCode() {
    return Objects.hash(filename, contentType, size);
  }

  @Override
  public String toString() {
    return "EmailAttachment{filename="
        + filename
        + ", contentType="
        + contentType
        + ", size="
        + size
        + "}";
  }
}
