package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Objects;

/**
 * A new API key, with its token: returned only by {@code apiKeys().create(...)}, so store it now.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ApiKeyCreated extends ApiKey {
  @JsonProperty("token")
  private final String token;

  @JsonCreator
  ApiKeyCreated(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("token_prefix") String tokenPrefix,
      @JsonProperty("permission") ApiKeyPermission permission,
      @JsonProperty("domain_id") String domainId,
      @JsonProperty("last_used_at") Instant lastUsedAt,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("expires_at") Instant expiresAt,
      @JsonProperty("parent_key_id") String parentKeyId,
      @JsonProperty("token") String token) {
    super(
        object,
        id,
        name,
        tokenPrefix,
        permission,
        domainId,
        lastUsedAt,
        createdAt,
        expiresAt,
        parentKeyId);
    this.token = token;
  }

  /**
   * The API key. Returned only here: store it now.
   *
   * @return the value
   */
  public String token() {
    return token;
  }

  @Override
  public boolean equals(Object o) {
    if (!super.equals(o)) {
      return false;
    }
    ApiKeyCreated that = (ApiKeyCreated) o;
    return Objects.equals(token, that.token);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), token);
  }

  @Override
  public String toString() {
    return "ApiKeyCreated{object="
        + object()
        + ", id="
        + id()
        + ", name="
        + name()
        + ", tokenPrefix="
        + tokenPrefix()
        + ", permission="
        + permission()
        + ", domainId="
        + domainId().orElse(null)
        + ", lastUsedAt="
        + lastUsedAt().orElse(null)
        + ", createdAt="
        + createdAt()
        + ", expiresAt="
        + expiresAt().orElse(null)
        + ", parentKeyId="
        + parentKeyId().orElse(null)
        + ", token=[redacted]"
        + "}";
  }
}
