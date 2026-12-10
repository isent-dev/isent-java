package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** What a DNS record is for. */
public enum DnsRecordPurpose {
  /** {@code "ownership"}. */
  OWNERSHIP("ownership"),
  /** {@code "dkim"}. */
  DKIM("dkim"),
  /** {@code "spf"}. */
  SPF("spf"),
  /** {@code "dmarc"}. */
  DMARC("dmarc"),
  /** {@code "receiving"}. */
  RECEIVING("receiving"),
  /** {@code "tracking"}. */
  TRACKING("tracking"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  DnsRecordPurpose(String value) {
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
  public static DnsRecordPurpose fromValue(String value) {
    for (DnsRecordPurpose candidate : values()) {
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
