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

/** {@code email.complained}: marked as spam; the address is suppressed. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailComplainedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailComplainedEvent(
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
    EmailComplainedEvent that = (EmailComplainedEvent) o;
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
    return "EmailComplainedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.complained}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("event")
    private final Complaint event;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("event") Complaint event) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.event = event;
    }

    /**
     * The complaint report.
     *
     * @return the value
     */
    public Complaint event() {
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

  /** The complaint report. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Complaint {
    @JsonProperty("recipients")
    private final List<String> recipients;

    @JsonProperty("feedbackType")
    private final String feedbackType;

    @JsonCreator
    Complaint(
        @JsonProperty("recipients") List<String> recipients,
        @JsonProperty("feedbackType") String feedbackType) {
      this.recipients = Values.list(recipients);
      this.feedbackType = feedbackType;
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
     * The feedback type.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> feedbackType() {
      return Optional.ofNullable(feedbackType);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      Complaint that = (Complaint) o;
      return Objects.equals(recipients, that.recipients)
          && Objects.equals(feedbackType, that.feedbackType);
    }

    @Override
    public int hashCode() {
      return Objects.hash(recipients, feedbackType);
    }

    @Override
    public String toString() {
      return "Complaint{recipients=" + recipients + ", feedbackType=" + feedbackType + "}";
    }
  }
}
