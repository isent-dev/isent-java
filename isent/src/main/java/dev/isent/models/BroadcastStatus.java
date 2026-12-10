package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Where a broadcast is. */
public enum BroadcastStatus {
  /** {@code "draft"}. */
  DRAFT("draft"),
  /** {@code "scheduled"}. */
  SCHEDULED("scheduled"),
  /** {@code "held"}. */
  HELD("held"),
  /** {@code "sending"}. */
  SENDING("sending"),
  /** {@code "sent"}. */
  SENT("sent"),
  /** {@code "canceled"}. */
  CANCELED("canceled"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  BroadcastStatus(String value) {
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
  public static BroadcastStatus fromValue(String value) {
    for (BroadcastStatus candidate : values()) {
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
