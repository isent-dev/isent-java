package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Where a webhook delivery is. */
public enum WebhookDeliveryStatus {
  /** {@code "pending"}. */
  PENDING("pending"),
  /** {@code "retrying"}. */
  RETRYING("retrying"),
  /** {@code "succeeded"}. */
  SUCCEEDED("succeeded"),
  /** {@code "failed"}. */
  FAILED("failed"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  WebhookDeliveryStatus(String value) {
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
  public static WebhookDeliveryStatus fromValue(String value) {
    for (WebhookDeliveryStatus candidate : values()) {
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
