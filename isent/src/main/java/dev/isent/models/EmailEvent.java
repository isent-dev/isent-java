package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/** One delivery event in an email's history. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailEvent {
  @JsonProperty("type")
  private final EmailEventType type;

  @JsonProperty("occurred_at")
  private final Instant occurredAt;

  @JsonProperty("data")
  private final Map<String, Object> data;

  @JsonCreator
  EmailEvent(
      @JsonProperty("type") EmailEventType type,
      @JsonProperty("occurred_at") Instant occurredAt,
      @JsonProperty("data") Map<String, Object> data) {
    this.type = type;
    this.occurredAt = occurredAt;
    this.data = Values.map(data);
  }

  /**
   * The type.
   *
   * @return the value
   */
  public EmailEventType type() {
    return type;
  }

  /**
   * The occurred at.
   *
   * @return the value
   */
  public Instant occurredAt() {
    return occurredAt;
  }

  /**
   * Event details: bounce type and diagnostic, clicked link, user agent ...
   *
   * @return the value
   */
  public Map<String, Object> data() {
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
    EmailEvent that = (EmailEvent) o;
    return Objects.equals(type, that.type)
        && Objects.equals(occurredAt, that.occurredAt)
        && Objects.equals(data, that.data);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type, occurredAt, data);
  }

  @Override
  public String toString() {
    return "EmailEvent{type=" + type + ", occurredAt=" + occurredAt + ", data=" + data + "}";
  }
}
