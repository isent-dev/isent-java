package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Marketing email to a segment. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Broadcast extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("segment_id")
  private final String segmentId;

  @JsonProperty("topic_id")
  private final String topicId;

  @JsonProperty("template_id")
  private final String templateId;

  @JsonProperty("from")
  private final String from;

  @JsonProperty("reply_to")
  private final String replyTo;

  @JsonProperty("subject")
  private final String subject;

  @JsonProperty("preview_text")
  private final String previewText;

  @JsonProperty("html")
  private final String html;

  @JsonProperty("text")
  private final String text;

  @JsonProperty("status")
  private final BroadcastStatus status;

  @JsonProperty("recipient_count")
  private final Long recipientCount;

  @JsonProperty("scheduled_at")
  private final Instant scheduledAt;

  @JsonProperty("sent_at")
  private final Instant sentAt;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonCreator
  Broadcast(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("segment_id") String segmentId,
      @JsonProperty("topic_id") String topicId,
      @JsonProperty("template_id") String templateId,
      @JsonProperty("from") String from,
      @JsonProperty("reply_to") String replyTo,
      @JsonProperty("subject") String subject,
      @JsonProperty("preview_text") String previewText,
      @JsonProperty("html") String html,
      @JsonProperty("text") String text,
      @JsonProperty("status") BroadcastStatus status,
      @JsonProperty("recipient_count") Long recipientCount,
      @JsonProperty("scheduled_at") Instant scheduledAt,
      @JsonProperty("sent_at") Instant sentAt,
      @JsonProperty("created_at") Instant createdAt) {
    this.object = object;
    this.id = id;
    this.name = name;
    this.segmentId = segmentId;
    this.topicId = topicId;
    this.templateId = templateId;
    this.from = from;
    this.replyTo = replyTo;
    this.subject = subject;
    this.previewText = previewText;
    this.html = html;
    this.text = text;
    this.status = status;
    this.recipientCount = recipientCount;
    this.scheduledAt = scheduledAt;
    this.sentAt = sentAt;
    this.createdAt = createdAt;
  }

  /**
   * Always {@code "broadcast"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with bc_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The name.
   *
   * @return the value
   */
  public String name() {
    return name;
  }

  /**
   * The segment id.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> segmentId() {
    return Optional.ofNullable(segmentId);
  }

  /**
   * The topic id.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> topicId() {
    return Optional.ofNullable(topicId);
  }

  /**
   * The template id.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> templateId() {
    return Optional.ofNullable(templateId);
  }

  /**
   * The from.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> from() {
    return Optional.ofNullable(from);
  }

  /**
   * The reply to.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> replyTo() {
    return Optional.ofNullable(replyTo);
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
   * The preview text.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> previewText() {
    return Optional.ofNullable(previewText);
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
   * The status.
   *
   * @return the value
   */
  public BroadcastStatus status() {
    return status;
  }

  /**
   * The recipient count.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Long> recipientCount() {
    return Optional.ofNullable(recipientCount);
  }

  /**
   * The scheduled at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> scheduledAt() {
    return Optional.ofNullable(scheduledAt);
  }

  /**
   * The sent at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> sentAt() {
    return Optional.ofNullable(sentAt);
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
    Broadcast that = (Broadcast) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(segmentId, that.segmentId)
        && Objects.equals(topicId, that.topicId)
        && Objects.equals(templateId, that.templateId)
        && Objects.equals(from, that.from)
        && Objects.equals(replyTo, that.replyTo)
        && Objects.equals(subject, that.subject)
        && Objects.equals(previewText, that.previewText)
        && Objects.equals(html, that.html)
        && Objects.equals(text, that.text)
        && Objects.equals(status, that.status)
        && Objects.equals(recipientCount, that.recipientCount)
        && Objects.equals(scheduledAt, that.scheduledAt)
        && Objects.equals(sentAt, that.sentAt)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        object,
        id,
        name,
        segmentId,
        topicId,
        templateId,
        from,
        replyTo,
        subject,
        previewText,
        html,
        text,
        status,
        recipientCount,
        scheduledAt,
        sentAt,
        createdAt);
  }

  @Override
  public String toString() {
    return "Broadcast{object="
        + object
        + ", id="
        + id
        + ", name="
        + name
        + ", segmentId="
        + segmentId
        + ", topicId="
        + topicId
        + ", templateId="
        + templateId
        + ", from="
        + from
        + ", replyTo="
        + replyTo
        + ", subject="
        + subject
        + ", previewText="
        + previewText
        + ", html="
        + html
        + ", text="
        + text
        + ", status="
        + status
        + ", recipientCount="
        + recipientCount
        + ", scheduledAt="
        + scheduledAt
        + ", sentAt="
        + sentAt
        + ", createdAt="
        + createdAt
        + "}";
  }
}
