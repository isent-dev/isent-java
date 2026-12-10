package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** A subscription preference contacts can opt into or out of. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Topic extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("description")
  private final String description;

  @JsonProperty("default_subscription")
  private final DefaultSubscription defaultSubscription;

  @JsonProperty("visibility")
  private final TopicVisibility visibility;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonCreator
  Topic(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("description") String description,
      @JsonProperty("default_subscription") DefaultSubscription defaultSubscription,
      @JsonProperty("visibility") TopicVisibility visibility,
      @JsonProperty("created_at") Instant createdAt) {
    this.object = object;
    this.id = id;
    this.name = name;
    this.description = description;
    this.defaultSubscription = defaultSubscription;
    this.visibility = visibility;
    this.createdAt = createdAt;
  }

  /**
   * Always {@code "topic"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with top_.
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
   * The description.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> description() {
    return Optional.ofNullable(description);
  }

  /**
   * The default subscription.
   *
   * @return the value
   */
  public DefaultSubscription defaultSubscription() {
    return defaultSubscription;
  }

  /**
   * The visibility.
   *
   * @return the value
   */
  public TopicVisibility visibility() {
    return visibility;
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
    Topic that = (Topic) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(description, that.description)
        && Objects.equals(defaultSubscription, that.defaultSubscription)
        && Objects.equals(visibility, that.visibility)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, name, description, defaultSubscription, visibility, createdAt);
  }

  @Override
  public String toString() {
    return "Topic{object="
        + object
        + ", id="
        + id
        + ", name="
        + name
        + ", description="
        + description
        + ", defaultSubscription="
        + defaultSubscription
        + ", visibility="
        + visibility
        + ", createdAt="
        + createdAt
        + "}";
  }
}
