package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.util.Objects;

/** What removing a contact from a segment returns. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SegmentContactRemoved extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("contacts_count")
  private final long contactsCount;

  @JsonCreator
  SegmentContactRemoved(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("contacts_count") Long contactsCount) {
    this.object = object;
    this.id = id;
    this.contactsCount = contactsCount == null ? 0L : contactsCount;
  }

  /**
   * Always {@code "segment"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * The unique id.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The contacts count.
   *
   * @return the value
   */
  public long contactsCount() {
    return contactsCount;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SegmentContactRemoved that = (SegmentContactRemoved) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && contactsCount == that.contactsCount;
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, contactsCount);
  }

  @Override
  public String toString() {
    return "SegmentContactRemoved{object="
        + object
        + ", id="
        + id
        + ", contactsCount="
        + contactsCount
        + "}";
  }
}
