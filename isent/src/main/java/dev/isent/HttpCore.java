package dev.isent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.isent.internal.Json;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.function.DoubleSupplier;

/**
 * The HTTP core every service uses: builds the request, sends it with {@link HttpClient}, retries
 * when safe, and turns the answer into a model or an {@link IsentException}. Calls are
 * asynchronous; the blocking services wait.
 */
final class HttpCore {
  /** Waits before a retry; replaced in tests. */
  interface Delayer {
    CompletableFuture<Void> delay(long millis);
  }

  static final Delayer REAL_DELAY = Timers::delay;

  final String apiKey;
  final String baseUrl;
  final Duration timeout;
  final int maxRetries;
  final Map<String, String> headers;
  final HttpClient http;
  final String userAgent;
  final Delayer delayer;
  final DoubleSupplier random;
  final Clock clock;
  private final ObjectMapper mapper = Json.mapper();

  HttpCore(
      String apiKey,
      String baseUrl,
      Duration timeout,
      int maxRetries,
      Map<String, String> headers,
      HttpClient http,
      Delayer delayer,
      DoubleSupplier random,
      Clock clock) {
    this.apiKey = apiKey;
    this.baseUrl = baseUrl;
    this.timeout = timeout;
    this.maxRetries = maxRetries;
    this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
    this.http = http;
    this.userAgent = "isent-java/" + IsentClient.VERSION;
    this.delayer = delayer;
    this.random = random;
    this.clock = clock;
  }

  <T> CompletableFuture<T> execute(Call<T> call, RequestOptions options) {
    return new Exchange<>(call, options == null ? RequestOptions.none() : options).start();
  }

  /** Waits for a call. Interrupting the thread cancels the call and throws {@code aborted}. */
  static <T> T await(CompletableFuture<T> future) {
    try {
      return future.get();
    } catch (InterruptedException e) {
      future.cancel(true);
      Thread.currentThread().interrupt();
      throw new IsentException(
          "aborted", "The request was aborted: the thread was interrupted.", e);
    } catch (CancellationException e) {
      throw new IsentException("aborted", "The request was aborted.", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IsentException("unknown_error", String.valueOf(cause), cause);
    }
  }

  static Throwable unwrap(Throwable error) {
    Throwable current = error;
    while ((current instanceof CompletionException || current instanceof ExecutionException)
        && current.getCause() != null) {
      current = current.getCause();
    }
    return current;
  }

  private static String nonBlank(String value) {
    return value == null || value.trim().isEmpty() ? null : value;
  }

  /**
   * One call: preparation, attempts and waits. Cancelling its future stops whatever step is
   * running.
   */
  @SuppressWarnings("FutureReturnValueIgnored")
  private final class Exchange<T> {
    private final Call<T> call;
    private final RequestOptions options;
    private final Duration callTimeout;
    private final int callMaxRetries;
    private final CompletableFuture<T> result = new CompletableFuture<>();
    private volatile CompletableFuture<?> current;
    private HttpRequest request;
    private boolean retryable;
    private int attempt;

    Exchange(Call<T> call, RequestOptions options) {
      this.call = call;
      this.options = options;
      this.callTimeout = options.timeout().orElse(timeout);
      this.callMaxRetries = options.maxRetries().orElse(maxRetries);
    }

    CompletableFuture<T> start() {
      result.whenComplete((value, error) -> {
        CompletableFuture<?> step = current;
        if (result.isCancelled() && step != null) {
          step.cancel(true);
        }
      });
      try {
        if (call.prepare == null) {
          request = buildRequest(call.body);
          send();
        } else {
          track(call.prepare.apply(http, callTimeout))
              .whenComplete((body, error) ->
                  guard(() -> {
                    if (error != null) {
                      finish(unwrap(error));
                      return;
                    }
                    request = buildRequest(body);
                    send();
                  }));
        }
      } catch (RuntimeException e) {
        result.completeExceptionally(e);
      }
      return result;
    }

    private <F extends CompletableFuture<?>> F track(F step) {
      current = step;
      if (result.isCancelled()) {
        step.cancel(true);
      }
      return step;
    }

    /**
     * Runs a step of the exchange in a completion callback. An exception thrown in a callback only
     * fails the future whenComplete returns, which nobody holds, so every one is routed to result.
     */
    private void guard(Runnable step) {
      try {
        step.run();
      } catch (RuntimeException e) {
        result.completeExceptionally(e);
      }
    }

    private void finish(Throwable error) {
      if (!(error instanceof CancellationException)) {
        result.completeExceptionally(error);
      }
    }

    private HttpRequest buildRequest(Object body) {
      StringBuilder url = new StringBuilder(baseUrl).append(call.path);
      appendQuery(url);
      HttpRequest.Builder builder =
          HttpRequest.newBuilder(URI.create(url.toString())).timeout(callTimeout);

      Map<String, String> extra = new LinkedHashMap<>();
      options.headers().forEach((name, value) -> extra.put(name.toLowerCase(Locale.ROOT), value));
      String idempotencyKey = null;
      if (call.idempotent) {
        // Only this call's key counts (a blank one is none).
        idempotencyKey = nonBlank(options.idempotencyKey().orElse(null));
        if (idempotencyKey == null) {
          idempotencyKey = nonBlank(extra.get("idempotency-key"));
        }
        if (idempotencyKey == null) {
          idempotencyKey = UuidV7.generate();
        }
        extra.remove("idempotency-key");
      }
      retryable = "GET".equals(call.method) || idempotencyKey != null;

      builder.setHeader(
          "accept", call.binaryDecoder == null ? "application/json" : "application/octet-stream");
      builder.setHeader("user-agent", userAgent);
      for (Map.Entry<String, String> header : headers.entrySet()) {
        String name = header.getKey().toLowerCase(Locale.ROOT);
        // A client-wide Idempotency-Key is never sent: it would turn every later send into a
        // replay of the first, and no other operation takes one.
        if (!name.equals("idempotency-key")) {
          builder.setHeader(name, header.getValue());
        }
      }
      extra.forEach(builder::setHeader);
      builder.setHeader("authorization", "Bearer " + apiKey);
      HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.noBody();
      if (body != null) {
        byte[] json;
        try {
          json = mapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
          throw new IllegalArgumentException(
              "The request body cannot be encoded as JSON: " + e.getOriginalMessage(), e);
        }
        builder.setHeader("content-type", "application/json");
        publisher = HttpRequest.BodyPublishers.ofByteArray(json);
      }
      if (idempotencyKey != null) {
        builder.setHeader("idempotency-key", idempotencyKey);
      }
      return builder.method(call.method, publisher).build();
    }

    private void appendQuery(StringBuilder url) {
      if (call.query == null) {
        return;
      }
      Map<?, ?> params = mapper.convertValue(call.query, Map.class);
      char separator = '?';
      for (Map.Entry<?, ?> param : params.entrySet()) {
        if (param.getValue() == null) {
          continue;
        }
        url.append(separator)
            .append(Call.encode(String.valueOf(param.getKey()), false))
            .append('=')
            .append(Call.encode(String.valueOf(param.getValue()), false));
        separator = '&';
      }
    }

    private void send() {
      if (result.isDone()) {
        return;
      }
      CompletableFuture<HttpResponse<byte[]>> exchange;
      try {
        exchange = http.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray());
      } catch (RuntimeException e) {
        onFailure(e);
        return;
      }
      CompletableFuture<HttpResponse<byte[]>> answer = new CompletableFuture<>();
      exchange.whenComplete((response, error) -> {
        if (error != null) {
          answer.completeExceptionally(error);
        } else {
          answer.complete(response);
        }
      });
      // The request timeout covers the headers; this covers the body too.
      Timers.expire(
          answer,
          callTimeout.toMillis(),
          () -> new java.util.concurrent.TimeoutException("No answer within the timeout."));
      answer.whenComplete((response, error) -> {
        if (error != null) {
          exchange.cancel(true);
        }
      });
      track(answer)
          .whenComplete((response, error) ->
              guard(() -> {
                if (error != null) {
                  onFailure(error);
                } else {
                  onResponse(response);
                }
              }));
    }

    private void onFailure(Throwable failure) {
      if (result.isDone()) {
        return;
      }
      Throwable cause = unwrap(failure);
      if (cause instanceof CancellationException) {
        return;
      }
      IsentException error;
      if (cause instanceof HttpTimeoutException
          || cause instanceof java.util.concurrent.TimeoutException) {
        error =
            new IsentException(
                "timeout", "No answer within " + callTimeout.toMillis() + " ms.", cause);
      } else {
        String detail = cause.getMessage() == null ? cause.toString() : cause.getMessage();
        error = new IsentException("network_error", "The request failed: " + detail, cause);
      }
      if (canRetry()) {
        retryAfter(Retry.backoffMillis(attempt, random));
      } else {
        result.completeExceptionally(error);
      }
    }

    private void onResponse(HttpResponse<byte[]> response) {
      if (result.isDone()) {
        return;
      }
      int status = response.statusCode();
      Map<String, List<String>> responseHeaders = lowercase(response.headers().map());
      ResponseInfo info = new ResponseInfo(status, responseHeaders);
      byte[] bytes = response.body() == null ? new byte[0] : response.body();
      if (status < 200 || status >= 300) {
        IsentException error = apiError(status, bytes, info);
        OptionalLong wait = Retry.parseRetryAfter(info.header("retry-after").orElse(null), clock);
        boolean waitable = wait.isEmpty() || wait.getAsLong() <= Retry.MAX_RETRY_AFTER_MS;
        if (Retry.transientStatus(status) && canRetry() && waitable) {
          retryAfter(wait.isPresent() ? wait.getAsLong() : Retry.backoffMillis(attempt, random));
        } else {
          result.completeExceptionally(error);
        }
        return;
      }
      try {
        result.complete(decode(bytes, info));
      } catch (IsentException e) {
        result.completeExceptionally(e);
      }
    }

    private boolean canRetry() {
      return retryable && attempt < callMaxRetries;
    }

    private void retryAfter(long millis) {
      attempt++;
      track(delayer.delay(millis))
          .whenComplete((ignored, error) ->
              guard(() -> {
                if (error == null) {
                  send();
                } else {
                  // A delay that fails (not one cancelled with the call) ends the call.
                  finish(unwrap(error));
                }
              }));
    }

    private T decode(byte[] bytes, ResponseInfo info) {
      T value =
          call.binaryDecoder == null ? decodeJson(bytes, info) : call.binaryDecoder.apply(bytes);
      if (value instanceof IsentObject) {
        ((IsentObject) value).attach(info);
      }
      return value;
    }

    private T decodeJson(byte[] bytes, ResponseInfo info) {
      JsonNode tree;
      try {
        tree = parse(bytes);
      } catch (NotJson e) {
        throw unknown(info, "The API answered with a body that is not JSON.", e.getCause());
      }
      if (tree == null || tree.isNull() || tree.isMissingNode()) {
        throw unknown(info, "The API answered " + info.statusCode() + " without a body.", null);
      }
      try {
        return mapper.readerFor(call.type).readValue(tree);
      } catch (IOException | IllegalArgumentException e) {
        throw unknown(
            info, "The API answered with a body this SDK cannot read: " + e.getMessage(), e);
      }
    }

    private JsonNode parse(byte[] bytes) {
      String text = new String(bytes, StandardCharsets.UTF_8);
      if (text.trim().isEmpty()) {
        return null;
      }
      try {
        return mapper.readTree(text);
      } catch (JsonProcessingException e) {
        throw new NotJson(e);
      }
    }

    private IsentException apiError(int status, byte[] bytes, ResponseInfo info) {
      JsonNode body;
      try {
        body = parse(bytes);
      } catch (NotJson e) {
        body = null;
      }
      if (body != null
          && body.isObject()
          && body.path("name").isTextual()
          && body.path("message").isTextual()) {
        // The status code is the HTTP status: the body's copy is not trusted (mocks and proxies get
        // it wrong).
        return new IsentException(
            body.get("name").asText(),
            body.get("message").asText(),
            status,
            info.requestId().orElse(null),
            info.headers(),
            null);
      }
      return unknown(info, "The API answered " + status + " without an error body.", null);
    }

    private IsentException unknown(ResponseInfo info, String message, Throwable cause) {
      return new IsentException(
          "unknown_error",
          message,
          info.statusCode(),
          info.requestId().orElse(null),
          info.headers(),
          cause);
    }
  }

  /** A body that is not JSON. */
  private static final class NotJson extends RuntimeException {
    private static final long serialVersionUID = 1L;

    NotJson(Throwable cause) {
      super(cause);
    }
  }

  static Map<String, List<String>> lowercase(Map<String, List<String>> headers) {
    Map<String, List<String>> out = new LinkedHashMap<>();
    headers.forEach((name, values) ->
        out.computeIfAbsent(name.toLowerCase(Locale.ROOT), key -> new ArrayList<>())
            .addAll(values));
    out.replaceAll((name, values) -> Collections.unmodifiableList(values));
    return out;
  }

  static Optional<String> env(
      java.util.function.Function<String, String> environment, String name) {
    return Optional.ofNullable(nonBlank(environment.apply(name)));
  }
}
