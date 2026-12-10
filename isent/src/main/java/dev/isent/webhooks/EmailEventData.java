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

/** The fields every {@code email.*} event's {@code data} has (except {@code email.received}). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmailEventData {
  @JsonProperty("email_id")
  private final String emailId;

  @JsonProperty("from")
  private final String from;

  @JsonProperty("to")
  private final List<String> to;

  @JsonProperty("subject")
  private final String subject;

  @JsonProperty("tags")
  private final List<EmailTag> tags;

  @JsonProperty("broadcast_id")
  private final String broadcastId;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonCreator
  EmailEventData(
      @JsonProperty("email_id") String emailId,
      @JsonProperty("from") String from,
      @JsonProperty("to") List<String> to,
      @JsonProperty("subject") String subject,
      @JsonProperty("tags") List<EmailTag> tags,
      @JsonProperty("broadcast_id") String broadcastId,
      @JsonProperty("created_at") Instant createdAt) {
    this.emailId = emailId;
    this.from = from;
    this.to = Values.list(to);
    this.subject = subject;
    this.tags = Values.list(tags);
    this.broadcastId = broadcastId;
    this.createdAt = createdAt;
  }

  /**
   * The email id.
   *
   * @return the value
   */
  public String emailId() {
    return emailId;
  }

  /**
   * The from.
   *
   * @return the value
   */
  public String from() {
    return from;
  }

  /**
   * The to.
   *
   * @return the items, never null
   */
  public List<String> to() {
    return to;
  }

  /**
   * The subject.
   *
   * @return the value
   */
  public String subject() {
    return subject;
  }

  /**
   * The tags.
   *
   * @return the items, never null
   */
  public List<EmailTag> tags() {
    return tags;
  }

  /**
   * The broadcast id.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> broadcastId() {
    return Optional.ofNullable(broadcastId);
  }

  /**
   * When the email was created.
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
    EmailEventData that = (EmailEventData) o;
    return Objects.equals(emailId, that.emailId)
        && Objects.equals(from, that.from)
        && Objects.equals(to, that.to)
        && Objects.equals(subject, that.subject)
        && Objects.equals(tags, that.tags)
        && Objects.equals(broadcastId, that.broadcastId)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(emailId, from, to, subject, tags, broadcastId, createdAt);
  }

  @Override
  public String toString() {
    return "EmailEventData{emailId="
        + emailId
        + ", from="
        + from
        + ", to="
        + to
        + ", subject="
        + subject
        + ", tags="
        + tags
        + ", broadcastId="
        + broadcastId
        + ", createdAt="
        + createdAt
        + "}";
  }
}
