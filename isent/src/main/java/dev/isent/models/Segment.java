package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A group of contacts to send broadcasts to. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Segment extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("filter")
  private final Map<String, Object> filter;

  @JsonProperty("contacts_count")
  private final long contactsCount;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonCreator
  Segment(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("filter") Map<String, Object> filter,
      @JsonProperty("contacts_count") Long contactsCount,
      @JsonProperty("created_at") Instant createdAt) {
    this.object = object;
    this.id = id;
    this.name = name;
    this.filter = filter == null ? null : Values.map(filter);
    this.contactsCount = contactsCount == null ? 0L : contactsCount;
    this.createdAt = createdAt;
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
   * Unique id, starts with seg_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The name.
   *
   * @return the value
   */
  public String name() {
    return name;
  }

  /**
   * The filter.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Map<String, Object>> filter() {
    return Optional.ofNullable(filter);
  }

  /**
   * The contacts count.
   *
   * @return the value
   */
  public long contactsCount() {
    return contactsCount;
  }

  /**
   * When it was created.
   *
   * @return the value
   */
  public Instant createdAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Segment that = (Segment) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(filter, that.filter)
        && contactsCount == that.contactsCount
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, name, filter, contactsCount, createdAt);
  }

  @Override
  public String toString() {
    return "Segment{object="
        + object
        + ", id="
        + id
        + ", name="
        + name
        + ", filter="
        + filter
        + ", contactsCount="
        + contactsCount
        + ", createdAt="
        + createdAt
        + "}";
  }
}
