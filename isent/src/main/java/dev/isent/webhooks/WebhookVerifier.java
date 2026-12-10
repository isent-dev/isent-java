package dev.isent.webhooks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import dev.isent.internal.Json;
import dev.isent.webhooks.WebhookVerificationException.Reason;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Verifies webhook requests (Standard Webhooks) and returns their typed event. The signature is
 * {@code v1,<base64>}: HMAC-SHA256 of {@code webhook-id.webhook-timestamp.body}, keyed with the
 * base64 part of the endpoint's {@code whsec_} secret, compared in constant time; the timestamp
 * must be within the tolerance (5 minutes by default) of now, in both directions.
 *
 * <pre>{@code
 * WebhookVerifier verifier = new WebhookVerifier(System.getenv("ISENT_WEBHOOK_SECRET"));
 * WebhookEvent event = verifier.verifyHeaders(rawBody, headers::get);
 * if (event instanceof EmailBouncedEvent) { ... }
 * }</pre>
 *
 * <p>Pass the raw body exactly as received: parsing and re-serializing it changes the bytes and
 * breaks the signature. A verifier is immutable and safe to share.
 */
public final class WebhookVerifier {
  /** The default tolerance, 300 seconds. */
  public static final Duration DEFAULT_TOLERANCE = Duration.ofMinutes(5);

  private final byte[] key;
  private final Duration tolerance;
  private final Clock clock;

  /**
   * A verifier with the default tolerance.
   *
   * @param secret the endpoint's signing secret, {@code whsec_...}
   * @throws WebhookVerificationException {@code invalid_secret} when the secret is not one
   */
  public WebhookVerifier(String secret) {
    this(secret, DEFAULT_TOLERANCE, Clock.systemUTC());
  }

  /**
   * A verifier.
   *
   * @param secret the endpoint's signing secret, {@code whsec_...}
   * @param tolerance how far the timestamp may be from now
   * @throws WebhookVerificationException {@code invalid_secret} when the secret is not one
   */
  public WebhookVerifier(String secret, Duration tolerance) {
    this(secret, tolerance, Clock.systemUTC());
  }

  /**
   * A verifier with its own clock (for tests).
   *
   * @param secret the endpoint's signing secret, {@code whsec_...}
   * @param tolerance how far the timestamp may be from now
   * @param clock the clock to compare the timestamp with
   * @throws WebhookVerificationException {@code invalid_secret} when the secret is not one
   */
  public WebhookVerifier(String secret, Duration tolerance, Clock clock) {
    this.key = secretBytes(secret);
    this.tolerance = Objects.requireNonNull(tolerance, "tolerance");
    if (tolerance.isNegative()) {
      throw new IllegalArgumentException("tolerance must not be negative");
    }
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /**
   * Verifies a request and returns its event.
   *
   * @param payload the raw body, exactly as received
   * @param headers the request headers, any letter case; values are strings, string arrays or
   *     collections; with Spring's {@code HttpHeaders}, pass {@code headers::get} to {@link
   *     #verifyHeaders(String, Function)}
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verify(String payload, Map<String, ?> headers) {
    Objects.requireNonNull(payload, "payload");
    return verify(payload.getBytes(StandardCharsets.UTF_8), headers);
  }

  /**
   * Verifies a request and returns its event.
   *
   * @param payload the raw body bytes, exactly as received
   * @param headers the request headers, any letter case
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verify(byte[] payload, Map<String, ?> headers) {
    Objects.requireNonNull(headers, "headers");
    List<String> ids = headerValues(headers, "webhook-id");
    List<String> timestamps = headerValues(headers, "webhook-timestamp");
    String signature = String.join(" ", headerValues(headers, "webhook-signature"));
    if (ids.isEmpty() || timestamps.isEmpty() || blankToNull(signature) == null) {
      throw new WebhookVerificationException(
          Reason.MISSING_HEADERS,
          "webhook-id, webhook-timestamp and webhook-signature are required.");
    }
    if (ids.size() > 1) {
      throw new WebhookVerificationException(
          Reason.INVALID_SIGNATURE, "webhook-id must not appear more than once.");
    }
    if (timestamps.size() > 1) {
      throw new WebhookVerificationException(
          Reason.INVALID_TIMESTAMP, "webhook-timestamp must not appear more than once.");
    }
    String singleId = ids.get(0);
    String singleTimestamp = timestamps.get(0);
    return verify(
        payload,
        name -> {
          if ("webhook-id".equals(name)) {
            return singleId;
          }
          if ("webhook-timestamp".equals(name)) {
            return singleTimestamp;
          }
          if ("webhook-signature".equals(name)) {
            return signature;
          }
          return null;
        });
  }

  /**
   * Verifies a request using a multi-value header lookup (such as Spring's {@code headers::get} or
   * {@code name -> Collections.list(request.getHeaders(name))}), preserving header multiplicity so
   * repeated {@code webhook-id} / {@code webhook-timestamp} headers are rejected while multiple
   * {@code webhook-signature} headers remain supported.
   *
   * @param payload the raw body, exactly as received
   * @param headerValues looks up all values for a header name
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verifyHeaders(
      String payload, Function<String, ? extends Collection<String>> headerValues) {
    Objects.requireNonNull(payload, "payload");
    return verifyHeaders(payload.getBytes(StandardCharsets.UTF_8), headerValues);
  }

  /**
   * Verifies a request using a multi-value header lookup (such as Spring's {@code headers::get} or
   * {@code name -> Collections.list(request.getHeaders(name))}).
   *
   * @param payload the raw body bytes, exactly as received
   * @param headerValues looks up all values for a header name
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verifyHeaders(
      byte[] payload, Function<String, ? extends Collection<String>> headerValues) {
    Objects.requireNonNull(payload, "payload");
    Objects.requireNonNull(headerValues, "headerValues");
    List<String> ids = nonNullValues(headerValues.apply("webhook-id"));
    List<String> timestamps = nonNullValues(headerValues.apply("webhook-timestamp"));
    String signature = String.join(" ", nonNullValues(headerValues.apply("webhook-signature")));
    if (ids.isEmpty() || timestamps.isEmpty() || blankToNull(signature) == null) {
      throw new WebhookVerificationException(
          Reason.MISSING_HEADERS,
          "webhook-id, webhook-timestamp and webhook-signature are required.");
    }
    if (ids.size() > 1) {
      throw new WebhookVerificationException(
          Reason.INVALID_SIGNATURE, "webhook-id must not appear more than once.");
    }
    if (timestamps.size() > 1) {
      throw new WebhookVerificationException(
          Reason.INVALID_TIMESTAMP, "webhook-timestamp must not appear more than once.");
    }
    String singleId = ids.get(0);
    String singleTimestamp = timestamps.get(0);
    return verify(
        payload,
        name -> {
          if ("webhook-id".equals(name)) {
            return singleId;
          }
          if ("webhook-timestamp".equals(name)) {
            return singleTimestamp;
          }
          if ("webhook-signature".equals(name)) {
            return signature;
          }
          return null;
        });
  }

  /**
   * Verifies a request and returns its event.
   *
   * @param payload the raw body, exactly as received
   * @param header looks a header up by lowercase name
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verify(String payload, Function<String, String> header) {
    Objects.requireNonNull(payload, "payload");
    return verify(payload.getBytes(StandardCharsets.UTF_8), header);
  }

  /**
   * Verifies a request and returns its event.
   *
   * @param payload the raw body bytes, exactly as received
   * @param header looks a single-valued header up by lowercase name; for Spring's {@code
   *     HttpHeaders} or servlet requests that may carry multiple header lines, prefer {@link
   *     #verifyHeaders(byte[], Function)}
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verify(byte[] payload, Function<String, String> header) {
    Objects.requireNonNull(payload, "payload");
    Objects.requireNonNull(header, "header");
    String id = blankToNull(header.apply("webhook-id"));
    String timestamp = blankToNull(header.apply("webhook-timestamp"));
    String signature = blankToNull(header.apply("webhook-signature"));
    if (id == null || timestamp == null || signature == null) {
      throw new WebhookVerificationException(
          Reason.MISSING_HEADERS,
          "webhook-id, webhook-timestamp and webhook-signature are required.");
    }
    if (hasCommaOrWhitespace(id)) {
      throw new WebhookVerificationException(
          Reason.INVALID_SIGNATURE, "webhook-id must not appear more than once.");
    }
    String normalizedSignature =
        signature
            .replaceAll("([A-Za-z0-9]+,[^\\s,]+)\\s*,\\s*(?=[A-Za-z0-9]+,)", "$1 ")
            .replaceAll("\\s+", " ");
    long seconds = parseTimestamp(timestamp);
    long age = clock.millis() / 1000 - seconds;
    long limit = tolerance.toSeconds();
    if (age > limit) {
      throw new WebhookVerificationException(
          Reason.TIMESTAMP_TOO_OLD,
          "The webhook is " + age + " s old; the tolerance is " + limit + " s.");
    }
    if (-age > limit) {
      throw new WebhookVerificationException(
          Reason.TIMESTAMP_TOO_NEW,
          "The webhook is " + -age + " s in the future; the tolerance is " + limit + " s.");
    }
    byte[] expected = hmac(key, id, timestamp, payload);
    boolean matched = false;
    for (String entry : entries(normalizedSignature)) {
      int comma = entry.indexOf(',');
      if (comma < 0 || !entry.substring(0, comma).equals("v1")) {
        continue;
      }
      byte[] candidate;
      try {
        candidate = Base64.getDecoder().decode(entry.substring(comma + 1));
      } catch (IllegalArgumentException e) {
        continue;
      }
      // Every candidate is compared, so the time taken does not depend on which one matches.
      matched |= MessageDigest.isEqual(candidate, expected);
    }
    if (!matched) {
      throw new WebhookVerificationException(
          Reason.INVALID_SIGNATURE, "No v1 signature in webhook-signature matches the payload.");
    }
    return parse(payload);
  }

  /**
   * The {@code webhook-signature} value ({@code v1,<base64>}) for a payload: for your tests, or to
   * sign your own events.
   *
   * @param id the {@code webhook-id}
   * @param timestamp Unix seconds, the {@code webhook-timestamp}
   * @param payload the body
   * @return the signature header value
   */
  public String sign(String id, long timestamp, String payload) {
    Objects.requireNonNull(payload, "payload");
    return sign(id, timestamp, payload.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * The {@code webhook-signature} value for a payload.
   *
   * @param id the {@code webhook-id}
   * @param timestamp Unix seconds, the {@code webhook-timestamp}
   * @param payload the body bytes
   * @return the signature header value
   */
  public String sign(String id, long timestamp, byte[] payload) {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(payload, "payload");
    return "v1,"
        + Base64.getEncoder().encodeToString(hmac(key, id, Long.toString(timestamp), payload));
  }

  /**
   * The {@code webhook-signature} value for a payload, signed with {@code secret}.
   *
   * @param secret the signing secret, {@code whsec_...}
   * @param id the {@code webhook-id}
   * @param timestamp Unix seconds, the {@code webhook-timestamp}
   * @param payload the body
   * @return the signature header value
   */
  public static String sign(String secret, String id, long timestamp, String payload) {
    return new WebhookVerifier(secret).sign(id, timestamp, payload);
  }

  private static WebhookEvent parse(byte[] payload) {
    JsonNode tree;
    try {
      tree = Json.mapper().readTree(payload);
    } catch (java.io.IOException e) {
      throw new WebhookVerificationException(Reason.INVALID_PAYLOAD, "The payload is not JSON.", e);
    }
    if (tree == null || !tree.isObject() || !tree.path("type").isTextual()) {
      throw new WebhookVerificationException(
          Reason.INVALID_PAYLOAD, "The payload is not an event ({ type, created_at, data }).");
    }
    try {
      return Json.mapper().treeToValue(tree, WebhookEvent.class);
    } catch (JsonProcessingException | IllegalArgumentException e) {
      throw new WebhookVerificationException(
          Reason.INVALID_PAYLOAD, "The event could not be read: " + e.getMessage(), e);
    }
  }

  private static long parseTimestamp(String timestamp) {
    if (!timestamp.matches("[0-9]{1,18}")) {
      throw new WebhookVerificationException(
          Reason.INVALID_TIMESTAMP, "webhook-timestamp is not Unix seconds.");
    }
    return Long.parseLong(timestamp);
  }

  private static byte[] secretBytes(String secret) {
    Objects.requireNonNull(secret, "secret");
    String raw = secret.startsWith("whsec_") ? secret.substring("whsec_".length()) : secret;
    try {
      byte[] bytes = Base64.getDecoder().decode(raw);
      if (bytes.length > 0) {
        return bytes;
      }
    } catch (IllegalArgumentException e) {
      // reported below
    }
    throw new WebhookVerificationException(
        Reason.INVALID_SECRET,
        "The signing secret is not a whsec_ secret (base64 after the prefix).");
  }

  private static byte[] hmac(byte[] key, String id, String timestamp, byte[] payload) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(key, "HmacSHA256"));
      mac.update((id + "." + timestamp + ".").getBytes(StandardCharsets.UTF_8));
      return mac.doFinal(payload);
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("HmacSHA256 is not available", e);
    }
  }

  private static List<String> headerValues(Map<String, ?> headers, String name) {
    List<String> out = new ArrayList<>();
    for (Map.Entry<String, ?> entry : headers.entrySet()) {
      if (entry.getKey() == null || !entry.getKey().toLowerCase(Locale.ROOT).equals(name)) {
        continue;
      }
      Object value = entry.getValue();
      if (value == null) {
        continue;
      }
      if (value instanceof String) {
        out.add((String) value);
      } else if (value instanceof String[]) {
        for (String item : (String[]) value) {
          if (item != null) {
            out.add(item);
          }
        }
      } else if (value instanceof Collection) {
        for (Object item : (Collection<?>) value) {
          if (item != null) {
            out.add(item.toString());
          }
        }
      } else {
        out.add(value.toString());
      }
    }
    return out;
  }

  /** The space-separated entries of webhook-signature. */
  private static List<String> entries(String signature) {
    List<String> out = new ArrayList<>();
    int start = 0;
    for (int i = 0; i <= signature.length(); i++) {
      if (i == signature.length() || signature.charAt(i) == ' ') {
        if (i > start) {
          out.add(signature.substring(start, i));
        }
        start = i + 1;
      }
    }
    return out;
  }

  private static List<String> nonNullValues(Collection<String> values) {
    List<String> out = new ArrayList<>(values == null ? 0 : values.size());
    if (values != null) {
      for (String item : values) {
        if (item != null) {
          out.add(item);
        }
      }
    }
    return out;
  }

  private static boolean hasCommaOrWhitespace(String s) {
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == ',' || Character.isWhitespace(c)) {
        return true;
      }
    }
    return false;
  }

  private static String blankToNull(String value) {
    return value == null || value.trim().isEmpty() ? null : value.trim();
  }

  @Override
  public String toString() {
    return "WebhookVerifier{tolerance=" + tolerance + "}";
  }
}
