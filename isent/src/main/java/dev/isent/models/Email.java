package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** An email, without its content: what lists, {@code update} and {@code cancel} return. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Email extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("from")
  private final String from;

  @JsonProperty("to")
  private final List<String> to;

  @JsonProperty("cc")
  private final List<String> cc;

  @JsonProperty("bcc")
  private final List<String> bcc;

  @JsonProperty("reply_to")
  private final List<String> replyTo;

  @JsonProperty("subject")
  private final String subject;

  @JsonProperty("tags")
  private final List<EmailTag> tags;

  @JsonProperty("attachments")
  private final List<EmailAttachment> attachments;

  @JsonProperty("status")
  private final EmailStatus status;

  @JsonProperty("last_event")
  private final EmailStatus lastEvent;

  @JsonProperty("broadcast_id")
  private final String broadcastId;

  @JsonProperty("template_id")
  private final String templateId;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonProperty("scheduled_at")
  private final Instant scheduledAt;

  @JsonProperty("sent_at")
  private final Instant sentAt;

  @JsonProperty("error")
  private final String error;

  @JsonCreator
  Email(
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
      @JsonProperty("error") String error) {
    this.object = object;
    this.id = id;
    this.from = from;
    this.to = Values.list(to);
    this.cc = Values.list(cc);
    this.bcc = Values.list(bcc);
    this.replyTo = Values.list(replyTo);
    this.subject = subject;
    this.tags = Values.list(tags);
    this.attachments = Values.list(attachments);
    this.status = status;
    this.lastEvent = lastEvent;
    this.broadcastId = broadcastId;
    this.templateId = templateId;
    this.createdAt = createdAt;
    this.scheduledAt = scheduledAt;
    this.sentAt = sentAt;
    this.error = error;
  }

  /**
   * Always {@code "email"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with em_.
   *
   * @return the value
   */
  public String id() {
    return id;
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
   * The cc.
   *
   * @return the items, never null
   */
  public List<String> cc() {
    return cc;
  }

  /**
   * The bcc.
   *
   * @return the items, never null
   */
  public List<String> bcc() {
    return bcc;
  }

  /**
   * The reply to.
   *
   * @return the items, never null
   */
  public List<String> replyTo() {
    return replyTo;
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
   * The attachments.
   *
   * @return the items, never null
   */
  public List<EmailAttachment> attachments() {
    return attachments;
  }

  /**
   * The status.
   *
   * @return the value
   */
  public EmailStatus status() {
    return status;
  }

  /**
   * The latest delivery event; the same as status.
   *
   * @return the value
   */
  public EmailStatus lastEvent() {
    return lastEvent;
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
   * The template id.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> templateId() {
    return Optional.ofNullable(templateId);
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
   * Why the email failed or was not sent.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> error() {
    return Optional.ofNullable(error);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Email that = (Email) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(from, that.from)
        && Objects.equals(to, that.to)
        && Objects.equals(cc, that.cc)
        && Objects.equals(bcc, that.bcc)
        && Objects.equals(replyTo, that.replyTo)
        && Objects.equals(subject, that.subject)
        && Objects.equals(tags, that.tags)
        && Objects.equals(attachments, that.attachments)
        && Objects.equals(status, that.status)
        && Objects.equals(lastEvent, that.lastEvent)
        && Objects.equals(broadcastId, that.broadcastId)
        && Objects.equals(templateId, that.templateId)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(scheduledAt, that.scheduledAt)
        && Objects.equals(sentAt, that.sentAt)
        && Objects.equals(error, that.error);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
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
  }

  @Override
  public String toString() {
    return "Email{object="
        + object
        + ", id="
        + id
        + ", from="
        + from
        + ", to="
        + to
        + ", cc="
        + cc
        + ", bcc="
        + bcc
        + ", replyTo="
        + replyTo
        + ", subject="
        + subject
        + ", tags="
        + tags
        + ", attachments="
        + attachments
        + ", status="
        + status
        + ", lastEvent="
        + lastEvent
        + ", broadcastId="
        + broadcastId
        + ", templateId="
        + templateId
        + ", createdAt="
        + createdAt
        + ", scheduledAt="
        + scheduledAt
        + ", sentAt="
        + sentAt
        + ", error="
        + error
        + "}";
  }
}
