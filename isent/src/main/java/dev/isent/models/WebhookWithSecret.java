package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * A webhook endpoint with its signing secret: returned only by {@code create} and {@code
 * rotateSecret}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class WebhookWithSecret extends Webhook {
  @JsonProperty("signing_secret")
  private final String signingSecret;

  @JsonCreator
  WebhookWithSecret(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("url") String url,
      @JsonProperty("description") String description,
      @JsonProperty("events") List<String> events,
      @JsonProperty("status") WebhookStatus status,
      @JsonProperty("failing_since") Instant failingSince,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("signing_secret") String signingSecret) {
    super(object, id, url, description, events, status, failingSince, createdAt);
    this.signingSecret = signingSecret;
  }

  /**
   * whsec_..., shown only by create and rotate-secret.
   *
   * @return the value
   */
  public String signingSecret() {
    return signingSecret;
  }

  @Override
  public boolean equals(Object o) {
    if (!super.equals(o)) {
      return false;
    }
    WebhookWithSecret that = (WebhookWithSecret) o;
    return Objects.equals(signingSecret, that.signingSecret);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), signingSecret);
  }

  @Override
  public String toString() {
    return "WebhookWithSecret{object="
        + object()
        + ", id="
        + id()
        + ", url="
        + url()
        + ", description="
        + description().orElse(null)
        + ", events="
        + events()
        + ", status="
        + status()
        + ", failingSince="
        + failingSince().orElse(null)
        + ", createdAt="
        + createdAt()
        + ", signingSecret=[redacted]"
        + "}";
  }
}
