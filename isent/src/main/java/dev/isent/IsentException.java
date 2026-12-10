package dev.isent;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Every failure, from the API ({@link #name()} is the API's error name, such as {@code not_found})
 * or from the client ({@code missing_api_key}, {@code network_error}, {@code timeout}, {@code
 * aborted}, {@code invalid_attachment}, {@code unknown_error}). Branch on {@link #name()} or {@link
 * #errorName()}, not on the message.
 */
public final class IsentException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private final String name;
  private final Integer statusCode;
  private final String requestId;
  private final transient Map<String, List<String>> headers;

  /**
   * An error without an HTTP response.
   *
   * @param name the error name
   * @param message what went wrong, for people
   */
  public IsentException(String name, String message) {
    this(name, message, null, null, null, null);
  }

  /**
   * An error without an HTTP response, with its cause.
   *
   * @param name the error name
   * @param message what went wrong, for people
   * @param cause the cause
   */
  public IsentException(String name, String message, Throwable cause) {
    this(name, message, null, null, null, cause);
  }

  /**
   * An error, with the response it came from.
   *
   * @param name the error name
   * @param message what went wrong, for people
   * @param statusCode the HTTP status, or null when no response arrived
   * @param requestId the platform request id, or null
   * @param headers the response headers keyed by lowercase name, or null
   * @param cause the cause, or null
   */
  public IsentException(
      String name,
      String message,
      Integer statusCode,
      String requestId,
      Map<String, List<String>> headers,
      Throwable cause) {
    super(message, cause);
    this.name = Objects.requireNonNull(name, "name");
    this.statusCode = statusCode;
    this.requestId = requestId;
    this.headers = headers == null ? Collections.emptyMap() : Collections.unmodifiableMap(headers);
  }

  /**
   * The error name exactly as the API sent it (names this SDK does not know yet included), or the
   * client's name.
   *
   * @return the name, such as {@code rate_limit_exceeded}
   */
  public String name() {
    return name;
  }

  /**
   * The error name as a constant; {@link ErrorName#UNRECOGNIZED} for a name this version does not
   * know.
   *
   * @return the constant
   */
  public ErrorName errorName() {
    return ErrorName.fromValue(name);
  }

  /**
   * The HTTP status of the answer; empty when no answer arrived (network errors, timeouts, client
   * checks).
   *
   * @return the status, or empty
   */
  public OptionalInt statusCode() {
    return statusCode == null ? OptionalInt.empty() : OptionalInt.of(statusCode);
  }

  /**
   * The platform's id for the request, from {@code x-request-id} or {@code x-vercel-id}.
   *
   * @return the request id, or empty
   */
  public Optional<String> requestId() {
    return Optional.ofNullable(requestId);
  }

  /**
   * The response headers, keyed by lowercase name; empty when no answer arrived.
   *
   * @return the headers
   */
  public Map<String, List<String>> headers() {
    return headers == null ? Collections.emptyMap() : headers;
  }

  /**
   * The first value of a response header, such as {@code retry-after}.
   *
   * @param name the header name, in any letter case
   * @return the value, or empty
   */
  public Optional<String> header(String name) {
    return ResponseInfo.first(headers(), name);
  }

  // getMessage() stays the API's message, for people; toString() adds the name and status for logs.
  @SuppressWarnings("OverrideThrowableToString")
  @Override
  public String toString() {
    StringBuilder out = new StringBuilder("IsentException[").append(name);
    if (statusCode != null) {
      out.append(", ").append(statusCode);
    }
    if (requestId != null) {
      out.append(", request ").append(requestId);
    }
    return out.append("]: ").append(getMessage()).toString();
  }
}
