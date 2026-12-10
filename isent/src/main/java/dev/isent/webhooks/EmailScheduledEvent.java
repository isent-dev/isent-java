package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.models.EmailTag;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** {@code email.scheduled}: accepted for sending later. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailScheduledEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailScheduledEvent(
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
    EmailScheduledEvent that = (EmailScheduledEvent) o;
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
    return "EmailScheduledEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.scheduled}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("scheduled_at")
    private final Instant scheduledAt;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("scheduled_at") Instant scheduledAt) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.scheduledAt = scheduledAt;
    }

    /**
     * The scheduled at.
     *
     * @return the value
     */
    public Instant scheduledAt() {
      return scheduledAt;
    }

    @Override
    public boolean equals(Object o) {
      if (!super.equals(o)) {
        return false;
      }
      Data that = (Data) o;
      return Objects.equals(scheduledAt, that.scheduledAt);
    }

    @Override
    public int hashCode() {
      return Objects.hash(super.hashCode(), scheduledAt);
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
          + ", scheduledAt="
          + scheduledAt
          + "}";
    }
  }
}
