package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.util.Objects;

/** What adding contacts to a segment returns. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SegmentContactsAdded extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("added")
  private final long added;

  @JsonProperty("contacts_count")
  private final long contactsCount;

  @JsonCreator
  SegmentContactsAdded(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("added") Long added,
      @JsonProperty("contacts_count") Long contactsCount) {
    this.object = object;
    this.id = id;
    this.added = added == null ? 0L : added;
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
   * Contacts found and added (unknown ones are skipped).
   *
   * @return the value
   */
  public long added() {
    return added;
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
    SegmentContactsAdded that = (SegmentContactsAdded) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && added == that.added
        && contactsCount == that.contactsCount;
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, added, contactsCount);
  }

  @Override
  public String toString() {
    return "SegmentContactsAdded{object="
        + object
        + ", id="
        + id
        + ", added="
        + added
        + ", contactsCount="
        + contactsCount
        + "}";
  }
}
