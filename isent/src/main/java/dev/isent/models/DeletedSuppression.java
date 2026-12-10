package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.util.Objects;

/** What removing a suppression returns. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class DeletedSuppression extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("email")
  private final String email;

  @JsonProperty("deleted")
  private final boolean deleted;

  @JsonCreator
  DeletedSuppression(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("email") String email,
      @JsonProperty("deleted") Boolean deleted) {
    this.object = object;
    this.id = id;
    this.email = email;
    this.deleted = deleted != null && deleted;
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
   * The unique id.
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
   * The deleted.
   *
   * @return the value
   */
  public boolean deleted() {
    return deleted;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DeletedSuppression that = (DeletedSuppression) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(email, that.email)
        && deleted == that.deleted;
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, email, deleted);
  }

  @Override
  public String toString() {
    return "DeletedSuppression{object="
        + object
        + ", id="
        + id
        + ", email="
        + email
        + ", deleted="
        + deleted
        + "}";
  }
}
