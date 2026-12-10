package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.models.Contact;
import java.time.Instant;
import java.util.Objects;

/** {@code contact.updated}: a contact changed, unsubscribed or changed topics. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ContactUpdatedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Contact data;

  @JsonCreator
  ContactUpdatedEvent(
      @JsonProperty("type") String type,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("data") Contact data) {
    super(type, createdAt);
    this.data = data;
  }

  /**
   * The event's payload.
   *
   * @return the payload
   */
  public Contact data() {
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
    ContactUpdatedEvent that = (ContactUpdatedEvent) o;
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
    return "ContactUpdatedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }
}
