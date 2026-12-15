package dev.isent;

import com.fasterxml.jackson.databind.JavaType;
import dev.isent.internal.Json;
import dev.isent.models.Page;
import java.io.ByteArrayOutputStream;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Function;

/** One API operation, as the services describe it to {@link HttpCore}. */
final class Call<T> {
  final String method;
  final String path;
  final JavaType type;
  Object query;
  Object body;
  boolean idempotent;
  Function<byte[], T> binaryDecoder;

  /** Builds the body when the call runs (reading attachments), within the call's timeout. */
  BiFunction<HttpClient, Duration, CompletableFuture<?>> prepare;

  private Call(String method, String path, JavaType type) {
    this.method = method;
    this.path = path;
    this.type = type;
  }

  static <T> Call<T> get(String path, Class<T> type) {
    return new Call<>("GET", path, Json.mapper().constructType(type));
  }

  static Call<AttachmentDownload> download(String path) {
    Call<AttachmentDownload> call = get(path, AttachmentDownload.class);
    call.binaryDecoder = AttachmentDownload::new;
    return call;
  }

  static <T> Call<Page<T>> list(String path, Class<T> item) {
    return new Call<>(
        "GET", path, Json.mapper().getTypeFactory().constructParametricType(Page.class, item));
  }

  static <T> Call<T> post(String path, Class<T> type) {
    return new Call<>("POST", path, Json.mapper().constructType(type));
  }

  static <T> Call<Page<T>> postList(String path, Class<T> item) {
    return new Call<>(
        "POST", path, Json.mapper().getTypeFactory().constructParametricType(Page.class, item));
  }

  static <T> Call<T> patch(String path, Class<T> type) {
    return new Call<>("PATCH", path, Json.mapper().constructType(type));
  }

  static <T> Call<Page<T>> patchList(String path, Class<T> item) {
    return new Call<>(
        "PATCH", path, Json.mapper().getTypeFactory().constructParametricType(Page.class, item));
  }

  static <T> Call<T> delete(String path, Class<T> type) {
    return new Call<>("DELETE", path, Json.mapper().constructType(type));
  }

  Call<T> query(Object params) {
    this.query = params;
    return this;
  }

  Call<T> body(Object body) {
    this.body = Objects.requireNonNull(body, "params");
    return this;
  }

  Call<T> idempotent() {
    this.idempotent = true;
    return this;
  }

  Call<T> prepare(BiFunction<HttpClient, Duration, CompletableFuture<?>> prepare) {
    this.prepare = prepare;
    return this;
  }

  /**
   * A path segment, percent-encoded. {@code @} and {@code +} stay readable (contacts and
   * suppressions by address). An empty id, {@code .} and {@code ..} are refused: a URL resolver
   * would turn the last two into another endpoint.
   */
  static String seg(String value) {
    Objects.requireNonNull(value, "id");
    if (value.isEmpty()) {
      throw new IllegalArgumentException("An id cannot be empty.");
    }
    if (value.equals(".") || value.equals("..")) {
      throw new IllegalArgumentException("\"" + value + "\" is not a valid id.");
    }
    return encode(value, true);
  }

  static String encode(String value, boolean path) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
      int c = b & 0xff;
      boolean unreserved =
          (c >= 'a' && c <= 'z')
              || (c >= 'A' && c <= 'Z')
              || (c >= '0' && c <= '9')
              || c == '-'
              || c == '_'
              || c == '.'
              || c == '~'
              || (path && (c == '@' || c == '+'));
      if (unreserved) {
        out.write(c);
      } else {
        out.write('%');
        out.write(Character.toUpperCase(Character.forDigit(c >> 4, 16)));
        out.write(Character.toUpperCase(Character.forDigit(c & 0xf, 16)));
      }
    }
    return new String(out.toByteArray(), StandardCharsets.US_ASCII);
  }
}
