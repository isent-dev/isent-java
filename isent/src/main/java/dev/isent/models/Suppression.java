package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** An address isent will not send to. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Suppression extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("email")
  private final String email;

  @JsonProperty("reason")
  private final SuppressionReason reason;

  @JsonProperty("source_email_id")
  private final String sourceEmailId;

  @JsonProperty("detail")
  private final String detail;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonCreator
  Suppression(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("email") String email,
      @JsonProperty("reason") SuppressionReason reason,
      @JsonProperty("source_email_id") String sourceEmailId,
      @JsonProperty("detail") String detail,
      @JsonProperty("created_at") Instant createdAt) {
    this.object = object;
    this.id = id;
    this.email = email;
    this.reason = reason;
    this.sourceEmailId = sourceEmailId;
    this.detail = detail;
    this.createdAt = createdAt;
  }

  /**
   * Always {@code "suppression"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with sup_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The email.
   *
   * @return the value
   */
  public String email() {
    return email;
  }

  /**
   * The reason.
   *
   * @return the value
   */
  public SuppressionReason reason() {
    return reason;
  }

  /**
   * The email that bounced or was marked as spam.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> sourceEmailId() {
    return Optional.ofNullable(sourceEmailId);
  }

  /**
   * The detail.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> detail() {
    return Optional.ofNullable(detail);
  }

  /**
   * When it was created.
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
    Suppression that = (Suppression) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(email, that.email)
        && Objects.equals(reason, that.reason)
        && Objects.equals(sourceEmailId, that.sourceEmailId)
        && Objects.equals(detail, that.detail)
        && Objects.equals(createdAt, that.createdAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, email, reason, sourceEmailId, detail, createdAt);
  }

  @Override
  public String toString() {
    return "Suppression{object="
        + object
        + ", id="
        + id
        + ", email="
        + email
        + ", reason="
        + reason
        + ", sourceEmailId="
        + sourceEmailId
        + ", detail="
        + detail
        + ", createdAt="
        + createdAt
        + "}";
  }
}
