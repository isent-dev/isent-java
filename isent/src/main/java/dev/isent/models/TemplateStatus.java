package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Whether a template has a published version. */
public enum TemplateStatus {
  /** {@code "draft"}. */
  DRAFT("draft"),
  /** {@code "published"}. */
  PUBLISHED("published"),
  /** A value this version of the SDK does not know yet. */
  UNKNOWN("unknown");

  private final String value;

  TemplateStatus(String value) {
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
  public static TemplateStatus fromValue(String value) {
    for (TemplateStatus candidate : values()) {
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
