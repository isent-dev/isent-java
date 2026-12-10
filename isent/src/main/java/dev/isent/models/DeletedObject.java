package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.util.Objects;

/** What a delete returns. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class DeletedObject extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("deleted")
  private final boolean deleted;

  @JsonCreator
  DeletedObject(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("deleted") Boolean deleted) {
    this.object = object;
    this.id = id;
    this.deleted = deleted != null && deleted;
  }

  /**
   * The object.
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
    DeletedObject that = (DeletedObject) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && deleted == that.deleted;
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, deleted);
  }

  @Override
  public String toString() {
    return "DeletedObject{object=" + object + ", id=" + id + ", deleted=" + deleted + "}";
  }
}
