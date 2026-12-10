package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.isent.models.BatchEmailParams;
import dev.isent.models.CreateContactParams;
import dev.isent.models.CreateDomainParams;
import dev.isent.models.Domain;
import dev.isent.models.Page;
import dev.isent.models.SendEmailParams;
import dev.isent.models.SendEmailResponse;
import dev.isent.models.SendEventParams;
import java.net.ServerSocket;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HttpBehaviorTest {
  private static final Pattern UUID_V7 =
      Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-7[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");
  private static final String ERROR =
      "{\"statusCode\":429,\"name\":\"rate_limit_exceeded\",\"message\":\"Slow down.\"}";

  private StubServer server;
  private final List<Long> delays = Collections.synchronizedList(new ArrayList<>());

  @BeforeEach
  void start() throws Exception {
    server = new StubServer();
  }

  @AfterEach
  void stop() {
    server.close();
  }

  private static <T extends Throwable> T catchThrowableOfType(
      ThrowingCallable call, Class<T> type) {
    return Assertions.catchThrowableOfType(type, call);
  }

  private IsentClient client() {
    return server.clientBuilder(delays).build();
  }

  private static SendEmailParams email() {
    return SendEmailParams.builder().to("amira@example.com").text("Hi").build();
  }

  private static BatchEmailParams batchEmail() {
    return BatchEmailParams.builder().to("amira@example.com").text("Hi").build();
  }

  // ---- configuration ----

  @Test
  void missingApiKeyIsAClearError() {
    IsentException error =
        catchThrowableOfType(
            () -> IsentClient.builder().environment(name -> null).build(), IsentException.class);
    assertThat(error.name()).isEqualTo("missing_api_key");
    assertThat(error.errorName()).isEqualTo(ErrorName.MISSING_API_KEY);
    assertThat(error.statusCode()).isEmpty();
    assertThat(error.getMessage()).contains("ISENT_API_KEY");
    assertThatThrownBy(() -> IsentClient.builder().apiKey("  ").environment(name -> null).build())
        .isInstanceOf(IsentException.class);
  }

  @Test
  void anHttpClientThatFollowsRedirectsIsRefused() {
    for (java.net.http.HttpClient.Redirect redirect :
        new java.net.http.HttpClient.Redirect[] {
          java.net.http.HttpClient.Redirect.NORMAL, java.net.http.HttpClient.Redirect.ALWAYS
        }) {
      java.net.http.HttpClient following =
          java.net.http.HttpClient.newBuilder().followRedirects(redirect).build();
      assertThatThrownBy(() -> IsentClient.builder().httpClient(following))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Redirect.NEVER");
    }
    IsentClient own =
        server.clientBuilder(delays).httpClient(java.net.http.HttpClient.newHttpClient()).build();
    own.domains().list();
    assertThat(server.last().path).isEqualTo("/v1/domains");
  }

  @Test
  void anApiRedirectIsAnErrorAndIsNotFollowed() {
    server.enqueue(json(307, "").header("location", server.url() + "/v1/elsewhere"));
    IsentException error =
        catchThrowableOfType(() -> client().domains().get("dom_1"), IsentException.class);
    assertThat(error.statusCode()).hasValue(307);
    assertThat(server.requests).extracting(r -> r.path).containsExactly("/v1/domains/dom_1");
  }

  @Test
  void apiKeyAndBaseUrlFallBackToTheEnvironment() {
    Map<String, String> env =
        Map.of("ISENT_API_KEY", "is_test_env", "ISENT_BASE_URL", server.url() + "/v1///");
    IsentClient client = IsentClient.builder().environment(env::get).build();
    client.domains().list();
    assertThat(server.last().header("authorization")).isEqualTo("Bearer is_test_env");
    assertThat(server.last().path).isEqualTo("/v1/domains");
  }

  @Test
  void theDefaultBaseUrlIsTheApi() {
    assertThat(IsentClient.DEFAULT_BASE_URL).isEqualTo("https://api.isent.dev/v1");
    assertThat(IsentClient.VERSION).isEqualTo(System.getProperty("isent.version"));
    assertThatThrownBy(() -> IsentClient.builder().timeout(Duration.ZERO))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> IsentClient.builder().maxRetries(-1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(IsentClient.builder().apiKey("k").environment(n -> null).build().toString())
        .doesNotContain("k");
  }

  @Test
  void clientAndCallHeadersAreSentButAuthorizationIsTheClients() {
    IsentClient client =
        server
            .clientBuilder(delays)
            .header("X-App", "shop")
            .header("Authorization", "nope")
            .build();
    client.domains().list(RequestOptions.builder().header("X-Trace", "t1").build());
    StubServer.Request request = server.last();
    assertThat(request.header("x-app")).isEqualTo("shop");
    assertThat(request.header("x-trace")).isEqualTo("t1");
    assertThat(request.header("authorization")).isEqualTo("Bearer is_test_key");
  }

  // ---- idempotency ----

  @Test
  void theIdempotentSendsGetAUuidV7Key() {
    IsentClient client = client();
    client.emails().send(email());
    String first = server.last().header("idempotency-key");
    client.emails().batch(List.of(batchEmail()));
    String second = server.last().header("idempotency-key");
    client.events().send(SendEventParams.builder().event("a.b").build());
    String third = server.last().header("idempotency-key");
    assertThat(List.of(first, second, third)).allMatch(key -> UUID_V7.matcher(key).matches());
    assertThat(List.of(first, second, third)).doesNotHaveDuplicates();
  }

  @Test
  void aCallersKeyIsSentAsGivenAndOnlyOnce() {
    IsentClient client = client();
    client.emails().send(email(), RequestOptions.builder().idempotencyKey("order-42").build());
    assertThat(server.last().header("idempotency-key")).isEqualTo("order-42");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);

    client
        .emails()
        .send(email(), RequestOptions.builder().header("Idempotency-Key", "hdr-1").build());
    assertThat(server.last().header("idempotency-key")).isEqualTo("hdr-1");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);

    client
        .emails()
        .send(
            email(),
            RequestOptions.builder()
                .idempotencyKey("opt-1")
                .header("idempotency-key", "hdr-2")
                .build());
    assertThat(server.last().header("idempotency-key")).isEqualTo("opt-1");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);
  }

  @Test
  void aBlankKeyCountsAsNone() {
    IsentClient client = client();
    client.emails().send(email(), RequestOptions.builder().idempotencyKey("  ").build());
    assertThat(server.last().header("idempotency-key")).matches(UUID_V7);
    client
        .events()
        .send(
            SendEventParams.builder().event("a.b").build(),
            RequestOptions.builder().header("Idempotency-Key", "").build());
    assertThat(server.last().header("idempotency-key")).matches(UUID_V7);
  }

  /** The three operations that take an Idempotency-Key, called with the given options. */
  static Stream<Arguments> idempotentOperations() {
    BiConsumer<IsentClient, RequestOptions> send = (c, o) -> c.emails().send(email(), o);
    BiConsumer<IsentClient, RequestOptions> batch =
        (c, o) -> c.emails().batch(Collections.singletonList(batchEmail()), o);
    BiConsumer<IsentClient, RequestOptions> event =
        (c, o) -> c.events().send(SendEventParams.builder().event("a.b").build(), o);
    return Stream.of(
        Arguments.of("emails.send", send),
        Arguments.of("emails.batch", batch),
        Arguments.of("events.send", event));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("idempotentOperations")
  void aClientWideIdempotencyKeyIsNeverUsedForTheIdempotentSends(
      String operation, BiConsumer<IsentClient, RequestOptions> call) {
    IsentClient client = server.clientBuilder(delays).header("Idempotency-Key", "fixed").build();
    RequestOptions none = RequestOptions.builder().build();

    call.accept(client, none);
    String first = server.last().header("idempotency-key");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);
    call.accept(client, none);
    String second = server.last().header("idempotency-key");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);
    assertThat(first).matches(UUID_V7).isNotEqualTo(second);
    assertThat(second).matches(UUID_V7);

    call.accept(
        client, RequestOptions.builder().header("Idempotency-Key", "per-call-header").build());
    assertThat(server.last().header("idempotency-key")).isEqualTo("per-call-header");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);

    call.accept(client, RequestOptions.builder().idempotencyKey("per-call-option").build());
    assertThat(server.last().header("idempotency-key")).isEqualTo("per-call-option");
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);

    call.accept(
        client, RequestOptions.builder().idempotencyKey(" ").header("Idempotency-Key", "").build());
    assertThat(server.last().header("idempotency-key")).matches(UUID_V7);
    assertThat(server.last().count("idempotency-key")).isEqualTo(1);
  }

  @Test
  void otherOperationsNeverSendAClientWideIdempotencyKey() {
    IsentClient client =
        server
            .clientBuilder(delays)
            .header("Idempotency-Key", "fixed")
            .header("X-App", "shop")
            .build();
    client.contacts().create(CreateContactParams.builder().email("amira@example.com").build());
    assertThat(server.last().count("idempotency-key")).isZero();
    assertThat(server.last().header("x-app")).isEqualTo("shop");
    client.domains().create(CreateDomainParams.builder().name("a.com").build());
    assertThat(server.last().count("idempotency-key")).isZero();
    client.domains().list();
    assertThat(server.last().count("idempotency-key")).isZero();
  }

  @Test
  void otherOperationsGetNoKey() {
    client().domains().create(CreateDomainParams.builder().name("a.com").build());
    assertThat(server.last().header("idempotency-key")).isNull();
  }

  // ---- retries ----

  @Test
  void a429IsRetriedAfterRetryAfterSecondsAndTheKeyIsReused() {
    server.enqueue(json(429, ERROR).header("retry-after", "2"));
    server.enqueue(json(503, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
    server.enqueue(json(200, "{\"id\":\"em_1\"}"));
    SendEmailResponse sent = client().emails().send(email());
    assertThat(sent.id()).isEqualTo("em_1");
    assertThat(server.requests).hasSize(3);
    assertThat(server.requests.stream().map(r -> r.header("idempotency-key")).distinct())
        .hasSize(1);
    // retry-after 2 s, then full jitter (random 0.5) over 1 s for the second retry.
    assertThat(delays).containsExactly(2000L, 500L);
  }

  @Test
  void retryAfterAsAnHttpDateIsReadAsGmtWhateverTheDefaultZone() {
    TimeZone saved = TimeZone.getDefault();
    TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
    try {
      Instant now = Instant.parse("2026-12-03T10:00:00Z");
      String date =
          DateTimeFormatter.RFC_1123_DATE_TIME.format(
              ZonedDateTime.ofInstant(now.plusSeconds(5), ZoneOffset.UTC));
      server.enqueue(json(429, ERROR).header("retry-after", date));
      IsentClient client =
          server.clientBuilder(delays).clock(Clock.fixed(now, ZoneOffset.UTC)).build();
      client.domains().list();
      assertThat(delays).containsExactly(5000L);
      assertThat(
              Retry.parseRetryAfter(
                  "Thu, 03 Dec 2026 10:00:07 GMT", Clock.fixed(now, ZoneOffset.UTC)))
          .hasValue(7000L);
    } finally {
      TimeZone.setDefault(saved);
    }
  }

  @Test
  void retryAfterTakesTheThreeHttpDateFormsAsGmtWhateverTheDefaultZone() {
    TimeZone saved = TimeZone.getDefault();
    TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
    try {
      Clock clock = Clock.fixed(Instant.parse("2026-12-03T10:00:00Z"), ZoneOffset.UTC);
      assertThat(Retry.parseRetryAfter("Thu, 03 Dec 2026 10:00:07 GMT", clock)).hasValue(7000L);
      assertThat(Retry.parseRetryAfter("Thursday, 03-Dec-26 10:00:07 GMT", clock)).hasValue(7000L);
      assertThat(Retry.parseRetryAfter("Thu Dec  3 10:00:07 2026", clock)).hasValue(7000L);
      // A two-digit year is at most 50 years ahead, else in the past century.
      assertThat(Retry.httpDate("Wednesday, 01-Jan-76 00:00:00 GMT", clock))
          .isEqualTo(Instant.parse("2076-01-01T00:00:00Z"));
      assertThat(Retry.httpDate("Saturday, 01-Jan-77 00:00:00 GMT", clock))
          .isEqualTo(Instant.parse("1977-01-01T00:00:00Z"));
      assertThat(Retry.httpDate("Thu Dec 3 10:00:07 2026 GMT", clock)).isNull();
    } finally {
      TimeZone.setDefault(saved);
    }
  }

  @Test
  void retryAfterParsing() {
    Clock clock = Clock.fixed(Instant.parse("2026-12-03T10:00:00Z"), ZoneOffset.UTC);
    assertThat(Retry.parseRetryAfter("1.5", clock)).hasValue(1500L);
    assertThat(Retry.parseRetryAfter("-3", clock)).hasValue(0L);
    assertThat(Retry.parseRetryAfter("Thu, 03 Dec 2026 09:00:00 GMT", clock)).hasValue(0L);
    assertThat(Retry.parseRetryAfter("soon", clock)).isEmpty();
    assertThat(Retry.parseRetryAfter(" ", clock)).isEmpty();
    assertThat(Retry.parseRetryAfter(null, clock)).isEmpty();
    assertThat(Retry.parseRetryAfter("NaN", clock)).isEmpty();
  }

  @Test
  void backoffIsFullJitterDoublingFromHalfASecondCappedAtEight() {
    assertThat(Retry.backoffMillis(0, () -> 0.999)).isEqualTo(499L);
    assertThat(Retry.backoffMillis(1, () -> 0.5)).isEqualTo(500L);
    assertThat(Retry.backoffMillis(3, () -> 1.0)).isEqualTo(4000L);
    assertThat(Retry.backoffMillis(10, () -> 1.0)).isEqualTo(8000L);
    assertThat(Retry.backoffMillis(40, () -> 0.0)).isZero();
  }

  @Test
  void aRetryAfterOverSixtySecondsIsNotWaitedFor() {
    server.enqueue(json(429, ERROR).header("retry-after", "61"));
    IsentException error =
        catchThrowableOfType(() -> client().domains().list(), IsentException.class);
    assertThat(error.name()).isEqualTo("rate_limit_exceeded");
    assertThat(error.header("Retry-After")).hasValue("61");
    assertThat(server.requests).hasSize(1);
    assertThat(delays).isEmpty();
  }

  @Test
  void retriesStopAtMaxRetries() {
    server.fallback(r -> json(500, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
    IsentException error =
        catchThrowableOfType(() -> client().domains().list(), IsentException.class);
    assertThat(error.statusCode()).hasValue(500);
    assertThat(server.requests).hasSize(3);
    assertThat(delays).containsExactly(250L, 500L);

    server.requests.clear();
    catchThrowableOfType(
        () -> client().domains().list(RequestOptions.builder().maxRetries(0).build()),
        IsentException.class);
    assertThat(server.requests).hasSize(1);
  }

  @Test
  void notImplementedAndClientErrorsAreNotRetried() {
    server.enqueue(json(501, "{\"name\":\"not_implemented\",\"message\":\"x\"}"));
    assertThatThrownBy(() -> client().domains().list()).isInstanceOf(IsentException.class);
    assertThat(server.requests).hasSize(1);
    server.enqueue(json(400, "{\"name\":\"validation_error\",\"message\":\"x\"}"));
    assertThatThrownBy(() -> client().domains().list()).isInstanceOf(IsentException.class);
    assertThat(server.requests).hasSize(2);
  }

  @Test
  void aPostWithoutAKeyIsNotRetried() {
    server.enqueue(json(429, ERROR).header("retry-after", "0"));
    assertThatThrownBy(
            () -> client().domains().create(CreateDomainParams.builder().name("a.com").build()))
        .isInstanceOf(IsentException.class);
    assertThat(server.requests).hasSize(1);
  }

  @Test
  void networkErrorsAreRetriedThenReported() throws Exception {
    int port;
    try (ServerSocket socket = new ServerSocket(0)) {
      port = socket.getLocalPort();
    }
    IsentClient client =
        server.clientBuilder(delays).baseUrl("http://127.0.0.1:" + port + "/v1").build();
    IsentException error =
        catchThrowableOfType(() -> client.domains().list(), IsentException.class);
    assertThat(error.name()).isEqualTo("network_error");
    assertThat(error.statusCode()).isEmpty();
    assertThat(delays).hasSize(2);
    delays.clear();
    catchThrowableOfType(
        () -> client.domains().create(CreateDomainParams.builder().name("a.com").build()),
        IsentException.class);
    assertThat(delays).isEmpty();
  }

  @Test
  void aSlowAnswerIsATimeoutAndIsRetried() {
    server.fallback(r -> json(200, "{}").delay(Duration.ofMillis(800)));
    IsentClient client = server.clientBuilder(delays).timeout(Duration.ofMillis(150)).build();
    IsentException error =
        catchThrowableOfType(() -> client.domains().list(), IsentException.class);
    assertThat(error.name()).isEqualTo("timeout");
    assertThat(delays).hasSize(2);
    IsentException perCall =
        catchThrowableOfType(
            () ->
                server
                    .clientBuilder(delays)
                    .build()
                    .domains()
                    .list(
                        RequestOptions.builder()
                            .timeout(Duration.ofMillis(100))
                            .maxRetries(0)
                            .build()),
            IsentException.class);
    assertThat(perCall.name()).isEqualTo("timeout");
  }

  // ---- errors and responses ----

  @Test
  void anApiErrorCarriesItsNameStatusRequestIdAndHeaders() {
    server.enqueue(
        json(404, "{\"statusCode\":0,\"name\":\"not_found\",\"message\":\"No such domain.\"}")
            .header("x-request-id", "req_1"));
    IsentException error =
        catchThrowableOfType(() -> client().domains().get("dom_x"), IsentException.class);
    assertThat(error.name()).isEqualTo("not_found");
    assertThat(error.errorName()).isEqualTo(ErrorName.NOT_FOUND);
    assertThat(error.getMessage()).isEqualTo("No such domain.");
    assertThat(error.statusCode()).hasValue(404);
    assertThat(error.requestId()).hasValue("req_1");
    assertThat(error.headers()).containsKey("x-request-id");
    assertThat(error.toString()).contains("not_found", "404", "req_1");
  }

  @Test
  void anUnknownErrorNameIsPreservedAndTheVercelIdIsTheFallbackRequestId() {
    server.enqueue(
        json(409, "{\"name\":\"brand_new_error\",\"message\":\"x\"}").header("x-vercel-id", "v1"));
    IsentException error =
        catchThrowableOfType(() -> client().domains().get("dom_x"), IsentException.class);
    assertThat(error.name()).isEqualTo("brand_new_error");
    assertThat(error.errorName()).isEqualTo(ErrorName.UNRECOGNIZED);
    assertThat(error.requestId()).hasValue("v1");
  }

  @Test
  void anErrorWithoutTheUsualBodyIsAnUnknownError() {
    server.enqueue(new StubServer.Response(502, "<html>bad gateway</html>"));
    IsentException error =
        catchThrowableOfType(
            () -> client().domains().list(RequestOptions.builder().maxRetries(0).build()),
            IsentException.class);
    assertThat(error.name()).isEqualTo("unknown_error");
    assertThat(error.statusCode()).hasValue(502);
  }

  @Test
  void aSuccessThatIsNotJsonIsAnUnknownError() {
    server.enqueue(new StubServer.Response(200, "ok"));
    assertThat(catchThrowableOfType(() -> client().domains().list(), IsentException.class).name())
        .isEqualTo("unknown_error");
    server.enqueue(new StubServer.Response(200, ""));
    assertThat(catchThrowableOfType(() -> client().domains().list(), IsentException.class).name())
        .isEqualTo("unknown_error");
    server.enqueue(json(200, "{\"data\":\"not a list\"}"));
    assertThat(catchThrowableOfType(() -> client().domains().list(), IsentException.class).name())
        .isEqualTo("unknown_error");
  }

  @Test
  void theResponseIsReachableFromTheResult() {
    server.enqueue(
        json(200, "{\"id\":\"em_1\"}")
            .header("ratelimit-limit", "10")
            .header("ratelimit-remaining", "9")
            .header("ratelimit-reset", "1")
            .header("idempotent-replayed", "true")
            .header("x-request-id", "req_2"));
    SendEmailResponse sent = client().emails().send(email());
    ResponseInfo info = sent.responseInfo().orElseThrow();
    assertThat(info.statusCode()).isEqualTo(200);
    assertThat(info.idempotentReplayed()).isTrue();
    assertThat(info.rateLimitLimit()).hasValue(10);
    assertThat(info.rateLimitRemaining()).hasValue(9);
    assertThat(info.rateLimitReset()).hasValue(1);
    assertThat(info.requestId()).hasValue("req_2");
    assertThat(info.header("RateLimit-Limit")).hasValue("10");
    assertThat(info.toString()).contains("200");

    server.enqueue(
        json(201, "{\"object\":\"list\",\"has_more\":false,\"data\":[{\"id\":\"dom_1\"}]}")
            .header("ratelimit-limit", "x"));
    Page<Domain> page = client().domains().list();
    assertThat(page.responseInfo().orElseThrow().statusCode()).isEqualTo(201);
    assertThat(page.responseInfo().orElseThrow().rateLimitLimit()).isEmpty();
    assertThat(page.responseInfo().orElseThrow().idempotentReplayed()).isFalse();
    assertThat(page.data().get(0).responseInfo()).isEmpty();
  }

  // ---- async ----

  @Test
  void asyncFailuresCarryTheIsentException() {
    server.enqueue(json(404, "{\"name\":\"not_found\",\"message\":\"x\"}"));
    CompletableFuture<Domain> future = client().async().domains().get("dom_x");
    assertThat(future)
        .failsWithin(5, TimeUnit.SECONDS)
        .withThrowableOfType(java.util.concurrent.ExecutionException.class)
        .withCauseInstanceOf(IsentException.class);
  }

  @Test
  void cancellingAFutureStopsTheRetries() throws Exception {
    server.fallback(r -> json(503, "{\"name\":\"internal_server_error\",\"message\":\"x\"}"));
    CompletableFuture<Void> gate = new CompletableFuture<>();
    IsentClient client =
        server
            .clientBuilder(delays)
            .delayer(millis -> {
              delays.add(millis);
              return gate;
            })
            .build();
    CompletableFuture<Page<Domain>> future = client.async().domains().list();
    for (int i = 0; i < 100 && delays.isEmpty(); i++) {
      Thread.sleep(20);
    }
    assertThat(future.cancel(true)).isTrue();
    assertThat(gate).isCancelled();
    Thread.sleep(100);
    assertThat(server.requests).hasSize(1);
    assertThatThrownBy(future::join).isInstanceOf(CancellationException.class);
  }

  @Test
  void interruptingABlockingCallAbortsIt() throws Exception {
    server.fallback(r -> json(200, "{}").delay(Duration.ofSeconds(2)));
    IsentClient client = client();
    List<Throwable> thrown = Collections.synchronizedList(new ArrayList<>());
    Thread caller =
        new Thread(() -> {
          try {
            client.domains().list();
          } catch (RuntimeException e) {
            thrown.add(e);
          }
        });
    caller.start();
    Thread.sleep(200);
    caller.interrupt();
    caller.join(5000);
    assertThat(thrown).singleElement().isInstanceOf(IsentException.class);
    assertThat(((IsentException) thrown.get(0)).name()).isEqualTo("aborted");
  }

  @Test
  void anIdMustNotBeEmpty() {
    assertThatThrownBy(() -> client().domains().get(""))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(Call.seg("a b/c?é")).isEqualTo("a%20b%2Fc%3F%C3%A9");
    assertThat(UuidV7.generate(0L)).startsWith("00000000-0000-7");
  }

  @Test
  void dotSegmentsAreNotIds() {
    IsentClient client = client();
    for (String id : new String[] {".", ".."}) {
      assertThatThrownBy(() -> client.domains().get(id))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("not a valid id");
      assertThatThrownBy(() -> client.contacts().topics().list(id))
          .isInstanceOf(IllegalArgumentException.class);
      assertThatThrownBy(() -> client.async().emails().get(id))
          .isInstanceOf(IllegalArgumentException.class);
    }
    assertThat(server.requests).isEmpty();
    assertThat(Call.seg("...")).isEqualTo("...");
    assertThat(Call.seg(".a")).isEqualTo(".a");
  }
}
