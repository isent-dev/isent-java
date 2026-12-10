package dev.isent;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * The status and headers of an API response: rate limits ({@code ratelimit-*}), {@code
 * idempotent-replayed} and the request id. Header names are lowercase.
 */
public final class ResponseInfo {
  private final int statusCode;
  private final Map<String, List<String>> headers;

  /**
   * A response's status and headers.
   *
   * @param statusCode the HTTP status
   * @param headers the headers, keyed by lowercase name
   */
  public ResponseInfo(int statusCode, Map<String, List<String>> headers) {
    this.statusCode = statusCode;
    this.headers = headers == null ? Collections.emptyMap() : Collections.unmodifiableMap(headers);
  }

  /**
   * The HTTP status, for example 201 when {@code suppressions().create(...)} added an address and
   * 200 when it was already listed.
   *
   * @return the status
   */
  public int statusCode() {
    return statusCode;
  }

  /**
   * Every header, keyed by lowercase name.
   *
   * @return the headers
   */
  public Map<String, List<String>> headers() {
    return headers;
  }

  /**
   * The first value of a header.
   *
   * @param name the header name, in any letter case
   * @return the value, or empty
   */
  public Optional<String> header(String name) {
    return first(headers, name);
  }

  /**
   * The platform's id for the request ({@code x-request-id}, else {@code x-vercel-id}); quote it to
   * support.
   *
   * @return the request id, or empty
   */
  public Optional<String> requestId() {
    Optional<String> id = header("x-request-id");
    return id.isPresent() ? id : header("x-vercel-id");
  }

  /**
   * Whether the API answered from its idempotency store: a send with the same {@code
   * Idempotency-Key} and body already happened, and nothing was sent again.
   *
   * @return true for a replayed answer
   */
  public boolean idempotentReplayed() {
    return header("idempotent-replayed").map(v -> v.trim().equalsIgnoreCase("true")).orElse(false);
  }

  /**
   * {@code ratelimit-limit}: requests allowed in the window.
   *
   * @return the limit, or empty
   */
  public OptionalLong rateLimitLimit() {
    return number("ratelimit-limit");
  }

  /**
   * {@code ratelimit-remaining}: requests left in the window.
   *
   * @return the remaining requests, or empty
   */
  public OptionalLong rateLimitRemaining() {
    return number("ratelimit-remaining");
  }

  /**
   * {@code ratelimit-reset}: seconds until the window resets.
   *
   * @return the seconds, or empty
   */
  public OptionalLong rateLimitReset() {
    return number("ratelimit-reset");
  }

  private OptionalLong number(String name) {
    Optional<String> value = header(name);
    if (value.isEmpty()) {
      return OptionalLong.empty();
    }
    try {
      return OptionalLong.of(Long.parseLong(value.get().trim()));
    } catch (NumberFormatException e) {
      return OptionalLong.empty();
    }
  }

  static Optional<String> first(Map<String, List<String>> headers, String name) {
    List<String> values = headers.get(name.toLowerCase(Locale.ROOT));
    return values == null || values.isEmpty()
        ? Optional.empty()
        : Optional.ofNullable(values.get(0));
  }

  @Override
  public String toString() {
    return "ResponseInfo{statusCode=" + statusCode + ", headers=" + headers + "}";
  }
}
