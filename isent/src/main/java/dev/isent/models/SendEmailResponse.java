package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import java.util.Objects;

/** The id of an email that was accepted. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SendEmailResponse extends IsentObject {
  @JsonProperty("id")
  private final String id;

  @JsonCreator
  SendEmailResponse(@JsonProperty("id") String id) {
    this.id = id;
  }

  /**
   * Unique id, starts with em_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SendEmailResponse that = (SendEmailResponse) o;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public String toString() {
    return "SendEmailResponse{id=" + id + "}";
  }
}
