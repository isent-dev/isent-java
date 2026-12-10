package dev.isent;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.function.Function;

/** A local HTTP server that records requests and answers from a script. */
final class StubServer implements AutoCloseable {
  static final class Request {
    final String method;
    final String path;
    final String query;
    final Map<String, List<String>> headers;
    final String body;

    Request(
        String method, String path, String query, Map<String, List<String>> headers, String body) {
      this.method = method;
      this.path = path;
      this.query = query;
      this.headers = headers;
      this.body = body;
    }

    String header(String name) {
      List<String> values = headers.get(name);
      return values == null ? null : values.get(0);
    }

    int count(String name) {
      List<String> values = headers.get(name);
      return values == null ? 0 : values.size();
    }
  }

  static final class Response {
    final int status;
    final Map<String, String> headers = new LinkedHashMap<>();
    final byte[] body;
    Duration delay = Duration.ZERO;
    boolean chunked;

    Response(int status, String body) {
      this.status = status;
      this.body = body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
    }

    Response(int status, byte[] body) {
      this.status = status;
      this.body = body;
    }

    Response header(String name, String value) {
      headers.put(name, value);
      return this;
    }

    Response delay(Duration delay) {
      this.delay = delay;
      return this;
    }

    /** Sends the body chunked, without a Content-Length. */
    Response chunked() {
      this.chunked = true;
      return this;
    }
  }

  private final HttpServer server;
  final List<Request> requests = new CopyOnWriteArrayList<>();
  private final ConcurrentLinkedQueue<Response> script = new ConcurrentLinkedQueue<>();
  private volatile Function<Request, Response> fallback = request -> json(200, "{}");

  StubServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.setExecutor(Executors.newCachedThreadPool());
    server.createContext("/", this::handle);
    server.start();
  }

  static Response json(int status, String body) {
    return new Response(status, body).header("content-type", "application/json");
  }

  StubServer enqueue(Response response) {
    script.add(response);
    return this;
  }

  StubServer fallback(Function<Request, Response> fallback) {
    this.fallback = fallback;
    return this;
  }

  String url() {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  Request last() {
    return requests.get(requests.size() - 1);
  }

  IsentClient.Builder clientBuilder(List<Long> delays) {
    return IsentClient.builder()
        .apiKey("is_test_key")
        .baseUrl(url() + "/v1")
        .environment(name -> null)
        .random(() -> 0.5)
        .delayer(millis -> {
          delays.add(millis);
          return java.util.concurrent.CompletableFuture.completedFuture(null);
        });
  }

  IsentClient client() {
    return clientBuilder(Collections.synchronizedList(new ArrayList<>())).build();
  }

  private void handle(HttpExchange exchange) throws IOException {
    Map<String, List<String>> headers = new LinkedHashMap<>();
    exchange
        .getRequestHeaders()
        .forEach(
            (name, values) -> headers.put(name.toLowerCase(Locale.ROOT), new ArrayList<>(values)));
    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    Request request =
        new Request(
            exchange.getRequestMethod(),
            exchange.getRequestURI().getRawPath(),
            exchange.getRequestURI().getRawQuery(),
            headers,
            body);
    requests.add(request);
    Response response = script.poll();
    if (response == null) {
      response = fallback.apply(request);
    }
    try {
      if (!response.delay.isZero()) {
        Thread.sleep(response.delay.toMillis());
      }
      response.headers.forEach((name, value) -> exchange.getResponseHeaders().add(name, value));
      exchange.sendResponseHeaders(
          response.status,
          response.chunked ? 0 : response.body.length == 0 ? -1 : response.body.length);
      if (response.body.length > 0) {
        try (OutputStream out = exchange.getResponseBody()) {
          out.write(response.body);
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (IOException e) {
      // the client went away (timeouts)
    } finally {
      exchange.close();
    }
  }

  @Override
  public void close() {
    server.stop(0);
  }
}
