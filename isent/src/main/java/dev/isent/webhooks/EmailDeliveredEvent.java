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

/** {@code email.delivered}: accepted by the recipient's mail server. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailDeliveredEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailDeliveredEvent(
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
    EmailDeliveredEvent that = (EmailDeliveredEvent) o;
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
    return "EmailDeliveredEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.delivered}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("event")
    private final Delivery event;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("event") Delivery event) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.event = event;
    }

    /**
     * The delivery report.
     *
     * @return the value
     */
    public Delivery event() {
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

  /** The delivery report. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Delivery {
    @JsonProperty("smtpResponse")
    private final String smtpResponse;

    @JsonProperty("recipients")
    private final List<String> recipients;

    @JsonCreator
    Delivery(
        @JsonProperty("smtpResponse") String smtpResponse,
        @JsonProperty("recipients") List<String> recipients) {
      this.smtpResponse = smtpResponse;
      this.recipients = Values.list(recipients);
    }

    /**
     * The smtp response.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> smtpResponse() {
      return Optional.ofNullable(smtpResponse);
    }

    /**
     * The recipients this report is about.
     *
     * @return the items, never null
     */
    public List<String> recipients() {
      return recipients;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      Delivery that = (Delivery) o;
      return Objects.equals(smtpResponse, that.smtpResponse)
          && Objects.equals(recipients, that.recipients);
    }

    @Override
    public int hashCode() {
      return Objects.hash(smtpResponse, recipients);
    }

    @Override
    public String toString() {
      return "Delivery{smtpResponse=" + smtpResponse + ", recipients=" + recipients + "}";
    }
  }
}
