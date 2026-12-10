package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Why an address is suppressed. */
public enum SuppressionReason {
  /** {@code "bounce"}. */
  BOUNCE("bounce"),
  /** {@code "complaint"}. */
  COMPLAINT("complaint"),
  /** {@code "unsubscribe"}. */
  UNSUBSCRIBE("unsubscribe"),
  /** {@code "manual"}. */
  MANUAL("manual"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  SuppressionReason(String value) {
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
  public static SuppressionReason fromValue(String value) {
    for (SuppressionReason candidate : values()) {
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
