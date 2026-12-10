package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** A webhook endpoint (without its signing secret). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Webhook extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("url")
  private final String url;

  @JsonProperty("description")
  private final String description;

  @JsonProperty("events")
  private final List<String> events;

  @JsonProperty("status")
  private final WebhookStatus status;

  @JsonProperty("failing_since")
  private final Instant failingSince;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonCreator
  Webhook(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("url") String url,
      @JsonProperty("description") String description,
      @JsonProperty("events") List<String> events,
      @JsonProperty("status") WebhookStatus status,
      @JsonProperty("failing_since") Instant failingSince,
      @JsonProperty("created_at") Instant createdAt) {
    this.object = object;
    this.id = id;
    this.url = url;
    this.description = description;
    this.events = Values.list(events);
    this.status = status;
    this.failingSince = failingSince;
    this.createdAt = createdAt;
  }

  /**
   * Always {@code "webhook"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with wh_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The url.
   *
   * @return the value
   */
  public String url() {
    return url;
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
   * The events.
   *
   * @return the items, never null
   */
  public List<String> events() {
    return events;
  }

  /**
   * The status.
   *
   * @return the value
   */
  public WebhookStatus status() {
    return status;
  }

  /**
   * Start of the current run of failed deliveries; null when healthy.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> failingSince() {
    return Optional.ofNullable(failingSince);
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
    Webhook that = (Webhook) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(url, that.url)
        && Objects.equals(description, that.description)
        && Objects.equals(events, that.events)
        && Objects.equals(status, that.status)
        && Objects.equals(failingSince, that.failingSince)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, url, description, events, status, failingSince, createdAt);
  }

  @Override
  public String toString() {
    return "Webhook{object="
        + object
        + ", id="
        + id
        + ", url="
        + url
        + ", description="
        + description
        + ", events="
        + events
        + ", status="
        + status
        + ", failingSince="
        + failingSince
        + ", createdAt="
        + createdAt
        + "}";
  }
}
