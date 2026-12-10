package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/** An automation run started by an event. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class AutomationRun {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("automation_id")
  private final String automationId;

  @JsonProperty("status")
  private final AutomationRunStatus status;

  @JsonCreator
  AutomationRun(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("automation_id") String automationId,
      @JsonProperty("status") AutomationRunStatus status) {
    this.object = object;
    this.id = id;
    this.automationId = automationId;
    this.status = status;
  }

  /**
   * Always {@code "automation_run"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with run_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The automation id.
   *
   * @return the value
   */
  public String automationId() {
    return automationId;
  }

  /**
   * The status.
   *
   * @return the value
   */
  public AutomationRunStatus status() {
    return status;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    AutomationRun that = (AutomationRun) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(automationId, that.automationId)
        && Objects.equals(status, that.status);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, id, automationId, status);
  }

  @Override
  public String toString() {
    return "AutomationRun{object="
        + object
        + ", id="
        + id
        + ", automationId="
        + automationId
        + ", status="
        + status
        + "}";
  }
}
