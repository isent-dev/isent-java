package dev.isent.webhooks;

import java.util.Locale;
import java.util.Objects;

/**
 * A webhook request that did not verify; {@link #reason()} says why. Answer such a request with
 * 400.
 */
public final class WebhookVerificationException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  /** Why a webhook did not verify. */
  public enum Reason {
    /** {@code webhook-id}, {@code webhook-timestamp} or {@code webhook-signature} is missing. */
    MISSING_HEADERS,
    /** {@code webhook-timestamp} is not Unix seconds. */
    INVALID_TIMESTAMP,
    /** The timestamp is older than the tolerance (a replay, or a slow queue). */
    TIMESTAMP_TOO_OLD,
    /** The timestamp is further in the future than the tolerance. */
    TIMESTAMP_TOO_NEW,
    /** The signing secret is not a {@code whsec_} secret. */
    INVALID_SECRET,
    /** No {@code v1} signature matches the payload. */
    INVALID_SIGNATURE,
    /** The payload is not an event. */
    INVALID_PAYLOAD;

    /**
     * The reason as the other isent SDKs spell it, such as {@code invalid_signature}.
     *
     * @return the snake_case name
     */
    public String value() {
      return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
      return value();
    }
  }

  private final Reason reason;

  /**
   * A verification failure.
   *
   * @param reason why
   * @param message what went wrong, for people
   */
  public WebhookVerificationException(Reason reason, String message) {
    this(reason, message, null);
  }

  /**
   * A verification failure with its cause.
   *
   * @param reason why
   * @param message what went wrong, for people
   * @param cause the cause
   */
  public WebhookVerificationException(Reason reason, String message, Throwable cause) {
    super(message, cause);
    this.reason = Objects.requireNonNull(reason, "reason");
  }

  /**
   * Why the webhook did not verify.
   *
   * @return the reason
   */
  public Reason reason() {
    return reason;
  }
}
