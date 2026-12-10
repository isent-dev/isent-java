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

/** {@code email.bounced}: permanently rejected; the address is suppressed. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailBouncedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailBouncedEvent(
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
    EmailBouncedEvent that = (EmailBouncedEvent) o;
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
    return "EmailBouncedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.bounced}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("event")
    private final Bounce event;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("event") Bounce event) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.event = event;
    }

    /**
     * The bounce report. email.bounced always means a permanent bounce.
     *
     * @return the value
     */
    public Bounce event() {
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

  /** The bounce report: always a permanent bounce. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Bounce {
    @JsonProperty("bounceType")
    private final String bounceType;

    @JsonProperty("bounceSubType")
    private final String bounceSubType;

    @JsonProperty("recipients")
    private final List<String> recipients;

    @JsonProperty("diagnostic")
    private final String diagnostic;

    @JsonCreator
    Bounce(
        @JsonProperty("bounceType") String bounceType,
        @JsonProperty("bounceSubType") String bounceSubType,
        @JsonProperty("recipients") List<String> recipients,
        @JsonProperty("diagnostic") String diagnostic) {
      this.bounceType = bounceType;
      this.bounceSubType = bounceSubType;
      this.recipients = Values.list(recipients);
      this.diagnostic = diagnostic;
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
      Bounce that = (Bounce) o;
      return Objects.equals(bounceType, that.bounceType)
          && Objects.equals(bounceSubType, that.bounceSubType)
          && Objects.equals(recipients, that.recipients)
          && Objects.equals(diagnostic, that.diagnostic);
    }

    @Override
    public int hashCode() {
      return Objects.hash(bounceType, bounceSubType, recipients, diagnostic);
    }

    @Override
    public String toString() {
      return "Bounce{bounceType="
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
