package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/** Subscribes a contact to a topic, or unsubscribes it. */
public final class TopicSubscription {
  @JsonProperty("id")
  private final String id;

  @JsonProperty("subscribed")
  private final boolean subscribed;

  @JsonCreator
  TopicSubscription(@JsonProperty("id") String id, @JsonProperty("subscribed") boolean subscribed) {
    this.id = id;
    this.subscribed = subscribed;
  }

  /**
   * A subscription change.
   *
   * @param topicId the topic's id
   * @param subscribed true to subscribe, false to unsubscribe
   * @return the change
   */
  public static TopicSubscription of(String topicId, boolean subscribed) {
    return new TopicSubscription(Objects.requireNonNull(topicId, "topicId"), subscribed);
  }

  /**
   * Subscribe to a topic.
   *
   * @param topicId the topic's id
   * @return the change
   */
  public static TopicSubscription subscribe(String topicId) {
    return of(topicId, true);
  }

  /**
   * Unsubscribe from a topic.
   *
   * @param topicId the topic's id
   * @return the change
   */
  public static TopicSubscription unsubscribe(String topicId) {
    return of(topicId, false);
  }

  /**
   * The topic's id.
   *
   * @return the id
   */
  public String id() {
    return id;
  }

  /**
   * Whether the contact is subscribed after the change.
   *
   * @return true to subscribe
   */
  public boolean subscribed() {
    return subscribed;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TopicSubscription)) {
      return false;
    }
    TopicSubscription that = (TopicSubscription) o;
    return subscribed == that.subscribed && Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, subscribed);
  }

  @Override
  public String toString() {
    return "TopicSubscription{id=" + id + ", subscribed=" + subscribed + "}";
  }
}
