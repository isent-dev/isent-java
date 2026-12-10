package dev.isent;

/**
 * The names an {@link IsentException} can carry: the API's error names (the {@code ApiError} enum
 * of the API contract) and the names the SDK uses for failures that never got an API answer.
 */
public enum ErrorName {
  /** The request does not match the contract. */
  VALIDATION_ERROR("validation_error"),
  /** No API key: from the API, or from the client when none was configured. */
  MISSING_API_KEY("missing_api_key"),
  /** The API key is unknown or revoked. */
  INVALID_API_KEY("invalid_api_key"),
  /** A sending-access key called an endpoint it may not use. */
  RESTRICTED_API_KEY("restricted_api_key"),
  /** Not allowed. */
  FORBIDDEN("forbidden"),
  /** No such object. */
  NOT_FOUND("not_found"),
  /** The object is not in a state that allows this. */
  CONFLICT("conflict"),
  /** Too many requests; see {@code retry-after}. */
  RATE_LIMIT_EXCEEDED("rate_limit_exceeded"),
  /** The daily quota is used up. */
  DAILY_QUOTA_EXCEEDED("daily_quota_exceeded"),
  /** The plan's monthly emails are used up. */
  MONTHLY_QUOTA_EXCEEDED("monthly_quota_exceeded"),
  /** The plan allows no more of these (domains, webhook endpoints). */
  PLAN_LIMIT_REACHED("plan_limit_reached"),
  /** Members-only sending until a domain is verified. */
  SENDING_RESTRICTED("sending_restricted"),
  /** The daily limit for new teams is reached. */
  DAILY_LIMIT_REACHED("daily_limit_reached"),
  /** The account's email address is not verified. */
  EMAIL_NOT_VERIFIED("email_not_verified"),
  /** Sending is paused because of the bounce or complaint rate. */
  SENDING_PAUSED("sending_paused"),
  /** The from address is not on a verified domain. */
  INVALID_FROM_ADDRESS("invalid_from_address"),
  /**
   * An attachment is invalid: from the API, or from the client when it could not be read or
   * fetched.
   */
  INVALID_ATTACHMENT("invalid_attachment"),
  /** {@code scheduled_at} could not be read or is out of range. */
  INVALID_SCHEDULED_AT("invalid_scheduled_at"),
  /** The Idempotency-Key is malformed. */
  INVALID_IDEMPOTENCY_KEY("invalid_idempotency_key"),
  /** The Idempotency-Key was used with another body. */
  INVALID_IDEMPOTENT_REQUEST("invalid_idempotent_request"),
  /** A request with the same Idempotency-Key is still running. */
  CONCURRENT_IDEMPOTENT_REQUESTS("concurrent_idempotent_requests"),
  /** A signature did not verify. */
  INVALID_SIGNATURE("invalid_signature"),
  /** The endpoint is not implemented. */
  NOT_IMPLEMENTED("not_implemented"),
  /** The API failed. */
  INTERNAL_SERVER_ERROR("internal_server_error"),
  /** Client: the request could not be sent, or the connection dropped. */
  NETWORK_ERROR("network_error"),
  /** Client: no complete answer within the timeout. */
  TIMEOUT("timeout"),
  /** Client: the call was cancelled (the calling thread was interrupted). */
  ABORTED("aborted"),
  /** Client: the API answered with something that is not its usual JSON. */
  UNKNOWN_ERROR("unknown_error"),
  /** A name this version of the SDK does not know; {@link IsentException#name()} has it. */
  UNRECOGNIZED("unrecognized");

  private final String value;

  ErrorName(String value) {
    this.value = value;
  }

  /**
   * The name as the API and {@link IsentException#name()} spell it.
   *
   * @return the wire name
   */
  public String value() {
    return value;
  }

  /**
   * The constant for a name.
   *
   * @param value the wire name
   * @return the constant, or {@link #UNRECOGNIZED}
   */
  public static ErrorName fromValue(String value) {
    for (ErrorName candidate : values()) {
      if (candidate != UNRECOGNIZED && candidate.value.equals(value)) {
        return candidate;
      }
    }
    return UNRECOGNIZED;
  }

  @Override
  public String toString() {
    return value;
  }
}
