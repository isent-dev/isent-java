package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import dev.isent.models.EmailTag;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** {@code email.suppressed}: recipients were skipped because they are suppressed. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailSuppressedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailSuppressedEvent(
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
    EmailSuppressedEvent that = (EmailSuppressedEvent) o;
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
    return "EmailSuppressedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.suppressed}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("recipients")
    private final List<String> recipients;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("recipients") List<String> recipients) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.recipients = Values.list(recipients);
    }

    /**
     * Recipients left out because they are on the suppression list.
     *
     * @return the items, never null
     */
    public List<String> recipients() {
      return recipients;
    }

    @Override
    public boolean equals(Object o) {
      if (!super.equals(o)) {
        return false;
      }
      Data that = (Data) o;
      return Objects.equals(recipients, that.recipients);
    }

    @Override
    public int hashCode() {
      return Objects.hash(super.hashCode(), recipients);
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
          + ", recipients="
          + recipients
          + "}";
    }
  }
}
