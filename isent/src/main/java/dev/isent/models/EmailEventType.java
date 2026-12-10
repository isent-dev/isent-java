package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The kind of a delivery event in an email's history. */
public enum EmailEventType {
  /** {@code "scheduled"}. */
  SCHEDULED("scheduled"),
  /** {@code "sent"}. */
  SENT("sent"),
  /** {@code "delivered"}. */
  DELIVERED("delivered"),
  /** {@code "delivery_delayed"}. */
  DELIVERY_DELAYED("delivery_delayed"),
  /** {@code "opened"}. */
  OPENED("opened"),
  /** {@code "clicked"}. */
  CLICKED("clicked"),
  /** {@code "bounced"}. */
  BOUNCED("bounced"),
  /** {@code "complained"}. */
  COMPLAINED("complained"),
  /** {@code "suppressed"}. */
  SUPPRESSED("suppressed"),
  /** {@code "failed"}. */
  FAILED("failed"),
  /** {@code "received"}. */
  RECEIVED("received"),
  /** {@code "canceled"}. */
  CANCELED("canceled"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  EmailEventType(String value) {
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
  public static EmailEventType fromValue(String value) {
    for (EmailEventType candidate : values()) {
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
