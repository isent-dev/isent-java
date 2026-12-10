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

/** One delivery of an event to a webhook endpoint. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class WebhookDelivery extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("webhook_id")
  private final String webhookId;

  @JsonProperty("event_id")
  private final String eventId;

  @JsonProperty("event_type")
  private final String eventType;

  @JsonProperty("status")
  private final WebhookDeliveryStatus status;

  @JsonProperty("attempt")
  private final long attempt;

  @JsonProperty("response_status")
  private final Long responseStatus;

  @JsonProperty("response_body")
  private final String responseBody;

  @JsonProperty("duration_ms")
  private final Long durationMs;

  @JsonProperty("next_attempt_at")
  private final Instant nextAttemptAt;

  @JsonProperty("last_attempt_at")
  private final Instant lastAttemptAt;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonProperty("payload")
  private final Map<String, Object> payload;

  @JsonCreator
  WebhookDelivery(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("webhook_id") String webhookId,
      @JsonProperty("event_id") String eventId,
      @JsonProperty("event_type") String eventType,
      @JsonProperty("status") WebhookDeliveryStatus status,
      @JsonProperty("attempt") Long attempt,
      @JsonProperty("response_status") Long responseStatus,
      @JsonProperty("response_body") String responseBody,
      @JsonProperty("duration_ms") Long durationMs,
      @JsonProperty("next_attempt_at") Instant nextAttemptAt,
      @JsonProperty("last_attempt_at") Instant lastAttemptAt,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("payload") Map<String, Object> payload) {
    this.object = object;
    this.id = id;
    this.webhookId = webhookId;
    this.eventId = eventId;
    this.eventType = eventType;
    this.status = status;
    this.attempt = attempt == null ? 0L : attempt;
    this.responseStatus = responseStatus;
    this.responseBody = responseBody;
    this.durationMs = durationMs;
    this.nextAttemptAt = nextAttemptAt;
    this.lastAttemptAt = lastAttemptAt;
    this.createdAt = createdAt;
    this.payload = Values.map(payload);
  }

  /**
   * Always {@code "webhook_delivery"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with whd_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The webhook id.
   *
   * @return the value
   */
  public String webhookId() {
    return webhookId;
  }

  /**
   * Sent as webhook-id; the same on every retry and replay.
   *
   * @return the value
   */
  public String eventId() {
    return eventId;
  }

  /**
   * The event type.
   *
   * @return the value
   */
  public String eventType() {
    return eventType;
  }

  /**
   * The status.
   *
   * @return the value
   */
  public WebhookDeliveryStatus status() {
    return status;
  }

  /**
   * The attempt.
   *
   * @return the value
   */
  public long attempt() {
    return attempt;
  }

  /**
   * The response status.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Long> responseStatus() {
    return Optional.ofNullable(responseStatus);
  }

  /**
   * The response body.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> responseBody() {
    return Optional.ofNullable(responseBody);
  }

  /**
   * The duration ms.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Long> durationMs() {
    return Optional.ofNullable(durationMs);
  }

  /**
   * The next attempt at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> nextAttemptAt() {
    return Optional.ofNullable(nextAttemptAt);
  }

  /**
   * The last attempt at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> lastAttemptAt() {
    return Optional.ofNullable(lastAttemptAt);
  }

  /**
   * When it was created.
   *
   * @return the value
   */
  public Instant createdAt() {
    return createdAt;
  }

  /**
   * The event as delivered: { type, created_at, data }.
   *
   * @return the value
   */
  public Map<String, Object> payload() {
    return payload;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    WebhookDelivery that = (WebhookDelivery) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(webhookId, that.webhookId)
        && Objects.equals(eventId, that.eventId)
        && Objects.equals(eventType, that.eventType)
        && Objects.equals(status, that.status)
        && attempt == that.attempt
        && Objects.equals(responseStatus, that.responseStatus)
        && Objects.equals(responseBody, that.responseBody)
        && Objects.equals(durationMs, that.durationMs)
        && Objects.equals(nextAttemptAt, that.nextAttemptAt)
        && Objects.equals(lastAttemptAt, that.lastAttemptAt)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(payload, that.payload);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        object,
        id,
        webhookId,
        eventId,
        eventType,
        status,
        attempt,
        responseStatus,
        responseBody,
        durationMs,
        nextAttemptAt,
        lastAttemptAt,
        createdAt,
        payload);
  }

  @Override
  public String toString() {
    return "WebhookDelivery{object="
        + object
        + ", id="
        + id
        + ", webhookId="
        + webhookId
        + ", eventId="
        + eventId
        + ", eventType="
        + eventType
        + ", status="
        + status
        + ", attempt="
        + attempt
        + ", responseStatus="
        + responseStatus
        + ", responseBody="
        + responseBody
        + ", durationMs="
        + durationMs
        + ", nextAttemptAt="
        + nextAttemptAt
        + ", lastAttemptAt="
        + lastAttemptAt
        + ", createdAt="
        + createdAt
        + ", payload="
        + payload
        + "}";
  }
}
