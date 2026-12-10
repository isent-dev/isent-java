package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * An event of a type this version of the SDK does not know yet (verified like any other); {@link
 * #data()} has its payload as a map.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class UnknownWebhookEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Map<String, Object> data;

  @JsonCreator
  UnknownWebhookEvent(
      @JsonProperty("type") String type,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("data") Map<String, Object> data) {
    super(type, createdAt);
    this.data = Values.map(data);
  }

  /**
   * The payload, keys as sent.
   *
   * @return the payload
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
    UnknownWebhookEvent that = (UnknownWebhookEvent) o;
    return Objects.equals(type(), that.type())
        && Objects.equals(createdAt(), that.createdAt())
        && data.equals(that.data);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type(), createdAt(), data);
  }

  @Override
  public String toString() {
    return "UnknownWebhookEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }
}
