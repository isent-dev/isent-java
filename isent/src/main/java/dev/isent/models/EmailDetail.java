package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** An email with its content and delivery events. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailDetail extends Email {
  @JsonProperty("html")
  private final String html;

  @JsonProperty("text")
  private final String text;

  @JsonProperty("events")
  private final List<EmailEvent> events;

  @JsonCreator
  EmailDetail(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("from") String from,
      @JsonProperty("to") List<String> to,
      @JsonProperty("cc") List<String> cc,
      @JsonProperty("bcc") List<String> bcc,
      @JsonProperty("reply_to") List<String> replyTo,
      @JsonProperty("subject") String subject,
      @JsonProperty("tags") List<EmailTag> tags,
      @JsonProperty("attachments") List<EmailAttachment> attachments,
      @JsonProperty("status") EmailStatus status,
      @JsonProperty("last_event") EmailStatus lastEvent,
      @JsonProperty("broadcast_id") String broadcastId,
      @JsonProperty("template_id") String templateId,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("scheduled_at") Instant scheduledAt,
      @JsonProperty("sent_at") Instant sentAt,
      @JsonProperty("error") String error,
      @JsonProperty("html") String html,
      @JsonProperty("text") String text,
      @JsonProperty("events") List<EmailEvent> events) {
    super(
        object,
        id,
        from,
        to,
        cc,
        bcc,
        replyTo,
        subject,
        tags,
        attachments,
        status,
        lastEvent,
        broadcastId,
        templateId,
        createdAt,
        scheduledAt,
        sentAt,
        error);
    this.html = html;
    this.text = text;
    this.events = Values.list(events);
  }

  /**
   * The html.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> html() {
    return Optional.ofNullable(html);
  }

  /**
   * The text.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> text() {
    return Optional.ofNullable(text);
  }

  /**
   * Delivery events, oldest first.
   *
   * @return the items, never null
   */
  public List<EmailEvent> events() {
    return events;
  }

  @Override
  public boolean equals(Object o) {
    if (!super.equals(o)) {
      return false;
    }
    EmailDetail that = (EmailDetail) o;
    return Objects.equals(html, that.html)
        && Objects.equals(text, that.text)
        && Objects.equals(events, that.events);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), html, text, events);
  }

  @Override
  public String toString() {
    return "EmailDetail{object="
        + object()
        + ", id="
        + id()
        + ", from="
        + from()
        + ", to="
        + to()
        + ", cc="
        + cc()
        + ", bcc="
        + bcc()
        + ", replyTo="
        + replyTo()
        + ", subject="
        + subject()
        + ", tags="
        + tags()
        + ", attachments="
        + attachments()
        + ", status="
        + status()
        + ", lastEvent="
        + lastEvent()
        + ", broadcastId="
        + broadcastId().orElse(null)
        + ", templateId="
        + templateId().orElse(null)
        + ", createdAt="
        + createdAt()
        + ", scheduledAt="
        + scheduledAt().orElse(null)
        + ", sentAt="
        + sentAt().orElse(null)
        + ", error="
        + error().orElse(null)
        + ", html="
        + html
        + ", text="
        + text
        + ", events="
        + events
        + "}";
  }
}
