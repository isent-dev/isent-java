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

/** An inbound message summary without its content. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReceivedEmail extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("direction")
  private final String direction;

  @JsonProperty("domain_id")
  private final String domainId;

  @JsonProperty("from")
  private final String from;

  @JsonProperty("to")
  private final List<String> to;

  @JsonProperty("subject")
  private final String subject;

  @JsonProperty("envelope_recipient")
  private final String envelopeRecipient;

  @JsonProperty("received_at")
  private final Instant receivedAt;

  @JsonCreator
  ReceivedEmail(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("direction") String direction,
      @JsonProperty("domain_id") String domainId,
      @JsonProperty("from") String from,
      @JsonProperty("to") List<String> to,
      @JsonProperty("subject") String subject,
      @JsonProperty("envelope_recipient") String envelopeRecipient,
      @JsonProperty("received_at") Instant receivedAt) {
    this.object = object;
    this.id = id;
    this.direction = direction;
    this.domainId = domainId;
    this.from = from;
    this.to = Values.list(to);
    this.subject = subject;
    this.envelopeRecipient = envelopeRecipient;
    this.receivedAt = receivedAt;
  }

  public String object() {
    return object;
  }

  public String id() {
    return id;
  }

  /** Always inbound. */
  public String direction() {
    return direction;
  }

  public Optional<String> domainId() {
    return Optional.ofNullable(domainId);
  }

  public String from() {
    return from;
  }

  public List<String> to() {
    return to;
  }

  public String subject() {
    return subject;
  }

  /** The receiving address from the SMTP envelope, if present. */
  public Optional<String> envelopeRecipient() {
    return Optional.ofNullable(envelopeRecipient);
  }

  public Instant receivedAt() {
    return receivedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ReceivedEmail that = (ReceivedEmail) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(direction, that.direction)
        && Objects.equals(domainId, that.domainId)
        && Objects.equals(from, that.from)
        && Objects.equals(to, that.to)
        && Objects.equals(subject, that.subject)
        && Objects.equals(envelopeRecipient, that.envelopeRecipient)
        && Objects.equals(receivedAt, that.receivedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        object, id, direction, domainId, from, to, subject, envelopeRecipient, receivedAt);
  }

  @Override
  public String toString() {
    return "ReceivedEmail{id=" + id + "}";
  }
}
