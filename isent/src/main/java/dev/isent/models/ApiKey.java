package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** An API key (without its token). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiKey extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("token_prefix")
  private final String tokenPrefix;

  @JsonProperty("permission")
  private final ApiKeyPermission permission;

  @JsonProperty("domain_id")
  private final String domainId;

  @JsonProperty("last_used_at")
  private final Instant lastUsedAt;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonProperty("expires_at")
  private final Instant expiresAt;

  @JsonProperty("parent_key_id")
  private final String parentKeyId;

  @JsonCreator
  ApiKey(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("token_prefix") String tokenPrefix,
      @JsonProperty("permission") ApiKeyPermission permission,
      @JsonProperty("domain_id") String domainId,
      @JsonProperty("last_used_at") Instant lastUsedAt,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("expires_at") Instant expiresAt,
      @JsonProperty("parent_key_id") String parentKeyId) {
    this.object = object;
    this.id = id;
    this.name = name;
    this.tokenPrefix = tokenPrefix;
    this.permission = permission;
    this.domainId = domainId;
    this.lastUsedAt = lastUsedAt;
    this.createdAt = createdAt;
    this.expiresAt = expiresAt;
    this.parentKeyId = parentKeyId;
  }

  /**
   * Always {@code "api_key"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with key_.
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
   * The start of the token, to recognise the key.
   *
   * @return the value
   */
  public String tokenPrefix() {
    return tokenPrefix;
  }

  /**
   * The permission.
   *
   * @return the value
   */
  public ApiKeyPermission permission() {
    return permission;
  }

  /**
   * The one domain a sending_access key may send from; null for all.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> domainId() {
    return Optional.ofNullable(domainId);
  }

  /**
   * The last used at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> lastUsedAt() {
    return Optional.ofNullable(lastUsedAt);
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
   * When the key stops working; empty when it never does. Keys from {@code isent login --web}
   * expire, and a key created with an expiring key expires with it.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> expiresAt() {
    return Optional.ofNullable(expiresAt);
  }

  /**
   * The API key this key was created with; empty when a person created it (in the dashboard or with
   * {@code isent login --web}). Revoking that key revokes this one too.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> parentKeyId() {
    return Optional.ofNullable(parentKeyId);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    ApiKey that = (ApiKey) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(tokenPrefix, that.tokenPrefix)
        && Objects.equals(permission, that.permission)
        && Objects.equals(domainId, that.domainId)
        && Objects.equals(lastUsedAt, that.lastUsedAt)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(expiresAt, that.expiresAt)
        && Objects.equals(parentKeyId, that.parentKeyId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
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
  }

  @Override
  public String toString() {
    return "ApiKey{object="
        + object
        + ", id="
        + id
        + ", name="
        + name
        + ", tokenPrefix="
        + tokenPrefix
        + ", permission="
        + permission
        + ", domainId="
        + domainId
        + ", lastUsedAt="
        + lastUsedAt
        + ", createdAt="
        + createdAt
        + ", expiresAt="
        + expiresAt
        + ", parentKeyId="
        + parentKeyId
        + "}";
  }
}
