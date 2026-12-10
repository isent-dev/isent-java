package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/** A contact's subscription to one topic. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ContactTopic {
  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("subscribed")
  private final boolean subscribed;

  @JsonCreator
  ContactTopic(
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("subscribed") Boolean subscribed) {
    this.id = id;
    this.name = name;
    this.subscribed = subscribed != null && subscribed;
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
   * The name.
   *
   * @return the value
   */
  public String name() {
    return name;
  }

  /**
   * Whether the contact receives broadcasts sent to this topic.
   *
   * @return the value
   */
  public boolean subscribed() {
    return subscribed;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ContactTopic that = (ContactTopic) o;
    return Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && subscribed == that.subscribed;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, subscribed);
  }

  @Override
  public String toString() {
    return "ContactTopic{id=" + id + ", name=" + name + ", subscribed=" + subscribed + "}";
  }
}
