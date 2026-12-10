package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A contact in your audience. {@link #properties()} keeps your keys as you set them. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Contact extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("email")
  private final String email;

  @JsonProperty("first_name")
  private final String firstName;

  @JsonProperty("last_name")
  private final String lastName;

  @JsonProperty("unsubscribed")
  private final boolean unsubscribed;

  @JsonProperty("properties")
  private final Map<String, Object> properties;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonProperty("updated_at")
  private final Instant updatedAt;

  @JsonCreator
  Contact(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("email") String email,
      @JsonProperty("first_name") String firstName,
      @JsonProperty("last_name") String lastName,
      @JsonProperty("unsubscribed") Boolean unsubscribed,
      @JsonProperty("properties") Map<String, Object> properties,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("updated_at") Instant updatedAt) {
    this.object = object;
    this.id = id;
    this.email = email;
    this.firstName = firstName;
    this.lastName = lastName;
    this.unsubscribed = unsubscribed != null && unsubscribed;
    this.properties = Values.map(properties);
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  /**
   * Always {@code "contact"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with ct_.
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
   * The first name.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> firstName() {
    return Optional.ofNullable(firstName);
  }

  /**
   * The last name.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> lastName() {
    return Optional.ofNullable(lastName);
  }

  /**
   * Unsubscribed from every broadcast.
   *
   * @return the value
   */
  public boolean unsubscribed() {
    return unsubscribed;
  }

  /**
   * The properties.
   *
   * @return the value
   */
  public Map<String, Object> properties() {
    return properties;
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
   * When it last changed.
   *
   * @return the value
   */
  public Instant updatedAt() {
    return updatedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Contact that = (Contact) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(email, that.email)
        && Objects.equals(firstName, that.firstName)
        && Objects.equals(lastName, that.lastName)
        && unsubscribed == that.unsubscribed
        && Objects.equals(properties, that.properties)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(updatedAt, that.updatedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        object, id, email, firstName, lastName, unsubscribed, properties, createdAt, updatedAt);
  }

  @Override
  public String toString() {
    return "Contact{object="
        + object
        + ", id="
        + id
        + ", email="
        + email
        + ", firstName="
        + firstName
        + ", lastName="
        + lastName
        + ", unsubscribed="
        + unsubscribed
        + ", properties="
        + properties
        + ", createdAt="
        + createdAt
        + ", updatedAt="
        + updatedAt
        + "}";
  }
}
