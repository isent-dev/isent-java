package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** An incoming message with parsed content and attachment metadata. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ReceivedEmailDetail extends ReceivedEmail {
  @JsonProperty("cc")
  private final List<String> cc;

  @JsonProperty("reply_to")
  private final List<String> replyTo;

  @JsonProperty("text")
  private final String text;

  @JsonProperty("html")
  private final String html;

  @JsonProperty("headers")
  private final Map<String, String> headers;

  @JsonProperty("message_id")
  private final String messageId;

  @JsonProperty("in_reply_to")
  private final String inReplyTo;

  @JsonProperty("error")
  private final String error;

  @JsonProperty("attachments")
  private final List<ReceivedEmailAttachment> attachments;

  @JsonCreator
  ReceivedEmailDetail(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("direction") String direction,
      @JsonProperty("domain_id") String domainId,
      @JsonProperty("from") String from,
      @JsonProperty("to") List<String> to,
      @JsonProperty("subject") String subject,
      @JsonProperty("envelope_recipient") String envelopeRecipient,
      @JsonProperty("received_at") Instant receivedAt,
      @JsonProperty("cc") List<String> cc,
      @JsonProperty("reply_to") List<String> replyTo,
      @JsonProperty("text") String text,
      @JsonProperty("html") String html,
      @JsonProperty("headers") Map<String, String> headers,
      @JsonProperty("message_id") String messageId,
      @JsonProperty("in_reply_to") String inReplyTo,
      @JsonProperty("error") String error,
      @JsonProperty("attachments") List<ReceivedEmailAttachment> attachments) {
    super(object, id, direction, domainId, from, to, subject, envelopeRecipient, receivedAt);
    this.cc = Values.list(cc);
    this.replyTo = Values.list(replyTo);
    this.text = text;
    this.html = html;
    this.headers = Values.map(headers);
    this.messageId = messageId;
    this.inReplyTo = inReplyTo;
    this.error = error;
    this.attachments = Values.list(attachments);
  }

  public List<String> cc() {
    return cc;
  }

  public List<String> replyTo() {
    return replyTo;
  }

  public Optional<String> text() {
    return Optional.ofNullable(text);
  }

  /** Untrusted message HTML. Sanitize before displaying it. */
  public Optional<String> html() {
    return Optional.ofNullable(html);
  }

  /** Original header names and values. */
  public Map<String, String> headers() {
    return headers;
  }

  public Optional<String> messageId() {
    return Optional.ofNullable(messageId);
  }

  public Optional<String> inReplyTo() {
    return Optional.ofNullable(inReplyTo);
  }

  public Optional<String> error() {
    return Optional.ofNullable(error);
  }

  public List<ReceivedEmailAttachment> attachments() {
    return attachments;
  }

  @Override
  public boolean equals(Object o) {
    if (!super.equals(o)) {
      return false;
    }
    ReceivedEmailDetail that = (ReceivedEmailDetail) o;
    return Objects.equals(cc, that.cc)
        && Objects.equals(replyTo, that.replyTo)
        && Objects.equals(text, that.text)
        && Objects.equals(html, that.html)
        && Objects.equals(headers, that.headers)
        && Objects.equals(messageId, that.messageId)
        && Objects.equals(inReplyTo, that.inReplyTo)
        && Objects.equals(error, that.error)
        && Objects.equals(attachments, that.attachments);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        super.hashCode(),
        cc,
        replyTo,
        text,
        html,
        headers,
        messageId,
        inReplyTo,
        error,
        attachments);
  }

  @Override
  public String toString() {
    return "ReceivedEmailDetail{id=" + id() + ", attachments=" + attachments.size() + "}";
  }
}
