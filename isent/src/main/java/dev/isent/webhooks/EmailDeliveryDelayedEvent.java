package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import dev.isent.models.EmailTag;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * {@code email.delivery_delayed}: delivery is taking longer; the email is still being retried (soft
 * bounces too).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailDeliveryDelayedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailDeliveryDelayedEvent(
      @JsonProperty("type") String type,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("data") Data data) {
    super(type, createdAt);
    this.data = data;
  }

  /**
   * The event's payload.
   *
   * @return the payload
   */
  public Data data() {
    return data;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EmailDeliveryDelayedEvent that = (EmailDeliveryDelayedEvent) o;
    return Objects.equals(type(), that.type())
        && Objects.equals(createdAt(), that.createdAt())
        && Objects.equals(data, that.data);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type(), createdAt(), data);
  }

  @Override
  public String toString() {
    return "EmailDeliveryDelayedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.delivery_delayed}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("event")
    private final Delay event;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("event") Delay event) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.event = event;
    }

    /**
     * The delay report, or a soft (transient) bounce: those arrive as email.delivery_delayed, never
     * as email.bounced.
     *
     * @return the value
     */
    public Delay event() {
      return event;
    }

    @Override
    public boolean equals(Object o) {
      if (!super.equals(o)) {
        return false;
      }
      Data that = (Data) o;
      return Objects.equals(event, that.event);
    }

    @Override
    public int hashCode() {
      return Objects.hash(super.hashCode(), event);
    }

    @Override
    public String toString() {
      return "Data{emailId="
          + emailId()
          + ", from="
          + from()
          + ", to="
          + to()
          + ", subject="
          + subject()
          + ", tags="
          + tags()
          + ", broadcastId="
          + broadcastId().orElse(null)
          + ", createdAt="
          + createdAt()
          + ", event="
          + event
          + "}";
    }
  }

  /** The delay report, or a soft (transient) bounce. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Delay {
    @JsonProperty("delayType")
    private final String delayType;

    @JsonProperty("expiresAt")
    private final String expiresAt;

    @JsonProperty("bounceType")
    private final String bounceType;

    @JsonProperty("bounceSubType")
    private final String bounceSubType;

    @JsonProperty("recipients")
    private final List<String> recipients;

    @JsonProperty("diagnostic")
    private final String diagnostic;

    @JsonCreator
    Delay(
        @JsonProperty("delayType") String delayType,
        @JsonProperty("expiresAt") String expiresAt,
        @JsonProperty("bounceType") String bounceType,
        @JsonProperty("bounceSubType") String bounceSubType,
        @JsonProperty("recipients") List<String> recipients,
        @JsonProperty("diagnostic") String diagnostic) {
      this.delayType = delayType;
      this.expiresAt = expiresAt;
      this.bounceType = bounceType;
      this.bounceSubType = bounceSubType;
      this.recipients = Values.list(recipients);
      this.diagnostic = diagnostic;
    }

    /**
     * The delay type.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> delayType() {
      return Optional.ofNullable(delayType);
    }

    /**
     * When delivery stops being retried.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> expiresAt() {
      return Optional.ofNullable(expiresAt);
    }

    /**
     * The bounce type.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> bounceType() {
      return Optional.ofNullable(bounceType);
    }

    /**
     * The bounce sub type.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> bounceSubType() {
      return Optional.ofNullable(bounceSubType);
    }

    /**
     * The recipients this report is about.
     *
     * @return the items, never null
     */
    public List<String> recipients() {
      return recipients;
    }

    /**
     * The receiving server's answer, e.g. 550 5.1.1 user unknown.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> diagnostic() {
      return Optional.ofNullable(diagnostic);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      Delay that = (Delay) o;
      return Objects.equals(delayType, that.delayType)
          && Objects.equals(expiresAt, that.expiresAt)
          && Objects.equals(bounceType, that.bounceType)
          && Objects.equals(bounceSubType, that.bounceSubType)
          && Objects.equals(recipients, that.recipients)
          && Objects.equals(diagnostic, that.diagnostic);
    }

    @Override
    public int hashCode() {
      return Objects.hash(delayType, expiresAt, bounceType, bounceSubType, recipients, diagnostic);
    }

    @Override
    public String toString() {
      return "Delay{delayType="
          + delayType
          + ", expiresAt="
          + expiresAt
          + ", bounceType="
          + bounceType
          + ", bounceSubType="
          + bounceSubType
          + ", recipients="
          + recipients
          + ", diagnostic="
          + diagnostic
          + "}";
    }
  }
}
