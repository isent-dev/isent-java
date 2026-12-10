package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The verification status of a domain or one of its DNS records. */
public enum DomainStatus {
  /** {@code "not_started"}. */
  NOT_STARTED("not_started"),
  /** {@code "pending"}. */
  PENDING("pending"),
  /** {@code "verified"}. */
  VERIFIED("verified"),
  /** {@code "temporary_failure"}. */
  TEMPORARY_FAILURE("temporary_failure"),
  /** {@code "failed"}. */
  FAILED("failed"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  DomainStatus(String value) {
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
  public static DomainStatus fromValue(String value) {
    for (DomainStatus candidate : values()) {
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
