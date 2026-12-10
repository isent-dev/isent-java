package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Where an automation run is. */
public enum AutomationRunStatus {
  /** {@code "running"}. */
  RUNNING("running"),
  /** {@code "waiting"}. */
  WAITING("waiting"),
  /** {@code "completed"}. */
  COMPLETED("completed"),
  /** {@code "failed"}. */
  FAILED("failed"),
  /** {@code "canceled"}. */
  CANCELED("canceled"),
  /** {@code "exited"}. */
  EXITED("exited"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  AutomationRunStatus(String value) {
    this.value = value;
  }

  /**
   * The value on the wire.
   *
   * @return the wire value
   */
  @JsonValue
  public String value() {
    return value;
  }

  /**
   * The constant for a wire value.
   *
   * @param value the wire value
   * @return the constant, or {@link #UNKNOWN} for a value this version does not know
   */
  @JsonCreator
  public static AutomationRunStatus fromValue(String value) {
    for (AutomationRunStatus candidate : values()) {
      if (candidate != UNKNOWN && candidate.value.equals(value)) {
        return candidate;
      }
    }
    return UNKNOWN;
  }

  @Override
  public String toString() {
    return value;
  }
}
