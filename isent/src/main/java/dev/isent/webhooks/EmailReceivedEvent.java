package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** {@code email.received}: an inbound email was received and parsed. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailReceivedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailReceivedEvent(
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
    EmailReceivedEvent that = (EmailReceivedEvent) o;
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
    return "EmailReceivedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.received}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data {
    @JsonProperty("email_id")
    private final String emailId;

    @JsonProperty("inbox_id")
    private final String inboxId;

    @JsonProperty("thread_id")
    private final String threadId;

    @JsonProperty("from")
    private final String from;

    @JsonProperty("to")
    private final List<String> to;

    @JsonProperty("cc")
    private final List<String> cc;

    @JsonProperty("subject")
    private final String subject;

    @JsonProperty("message_id")
    private final String messageId;

    @JsonProperty("attachments")
    private final List<Attachment> attachments;

    @JsonProperty("created_at")
    private final Instant createdAt;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("inbox_id") String inboxId,
        @JsonProperty("thread_id") String threadId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("cc") List<String> cc,
        @JsonProperty("subject") String subject,
        @JsonProperty("message_id") String messageId,
        @JsonProperty("attachments") List<Attachment> attachments,
        @JsonProperty("created_at") Instant createdAt) {
      this.emailId = emailId;
      this.inboxId = inboxId;
      this.threadId = threadId;
      this.from = from;
      this.to = Values.list(to);
      this.cc = Values.list(cc);
      this.subject = subject;
      this.messageId = messageId;
      this.attachments = Values.list(attachments);
      this.createdAt = createdAt;
    }

    /**
     * The stored inbound email.
     *
     * @return the value
     */
    public String emailId() {
      return emailId;
    }

    /**
     * The inbox it was filed in, if any.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> inboxId() {
      return Optional.ofNullable(inboxId);
    }

    /**
     * The thread id.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> threadId() {
      return Optional.ofNullable(threadId);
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
     * The subject.
     *
     * @return the value
     */
    public String subject() {
      return subject;
    }

    /**
     * The Message-ID header.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> messageId() {
      return Optional.ofNullable(messageId);
    }

    /**
     * The attachments.
     *
     * @return the items, never null
     */
    public List<Attachment> attachments() {
      return attachments;
    }

    /**
     * When isent received it.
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
      Data that = (Data) o;
      return Objects.equals(emailId, that.emailId)
          && Objects.equals(inboxId, that.inboxId)
          && Objects.equals(threadId, that.threadId)
          && Objects.equals(from, that.from)
          && Objects.equals(to, that.to)
          && Objects.equals(cc, that.cc)
          && Objects.equals(subject, that.subject)
          && Objects.equals(messageId, that.messageId)
          && Objects.equals(attachments, that.attachments)
          && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
      return Objects.hash(
          emailId, inboxId, threadId, from, to, cc, subject, messageId, attachments, createdAt);
    }

    @Override
    public String toString() {
      return "Data{emailId="
          + emailId
          + ", inboxId="
          + inboxId
          + ", threadId="
          + threadId
          + ", from="
          + from
          + ", to="
          + to
          + ", cc="
          + cc
          + ", subject="
          + subject
          + ", messageId="
          + messageId
          + ", attachments="
          + attachments
          + ", createdAt="
          + createdAt
          + "}";
    }
  }

  /** An attachment of the received email (metadata only). */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Attachment {
    @JsonProperty("filename")
    private final String filename;

    @JsonProperty("content_type")
    private final String contentType;

    @JsonProperty("size")
    private final long size;

    @JsonCreator
    Attachment(
        @JsonProperty("filename") String filename,
        @JsonProperty("content_type") String contentType,
        @JsonProperty("size") Long size) {
      this.filename = filename;
      this.contentType = contentType;
      this.size = size == null ? 0L : size;
    }

    /**
     * The filename.
     *
     * @return the value
     */
    public String filename() {
      return filename;
    }

    /**
     * MIME type.
     *
     * @return the value
     */
    public String contentType() {
      return contentType;
    }

    /**
     * Bytes.
     *
     * @return the value
     */
    public long size() {
      return size;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      Attachment that = (Attachment) o;
      return Objects.equals(filename, that.filename)
          && Objects.equals(contentType, that.contentType)
          && size == that.size;
    }

    @Override
    public int hashCode() {
      return Objects.hash(filename, contentType, size);
    }

    @Override
    public String toString() {
      return "Attachment{filename="
          + filename
          + ", contentType="
          + contentType
          + ", size="
          + size
          + "}";
    }
  }
}
