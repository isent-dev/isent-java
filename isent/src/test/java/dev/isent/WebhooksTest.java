package dev.isent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.fasterxml.jackson.databind.JsonNode;
import dev.isent.webhooks.ContactCreatedEvent;
import dev.isent.webhooks.EmailDeliveredEvent;
import dev.isent.webhooks.EmailReceivedEvent;
import dev.isent.webhooks.UnknownWebhookEvent;
import dev.isent.webhooks.WebhookEvent;
import dev.isent.webhooks.WebhookVerificationException;
import dev.isent.webhooks.WebhookVerificationException.Reason;
import dev.isent.webhooks.WebhookVerifier;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WebhooksTest {
  static final JsonNode VECTORS = Spec.read("tests/contract/webhook-vectors.json");
  static final String SECRET = VECTORS.get("secret").asText();

  static Stream<Arguments> vectors() {
    List<Arguments> out = new ArrayList<>();
    VECTORS.get("cases").forEach(c -> out.add(Arguments.of(c.get("name").asText(), c)));
    return out.stream();
  }

  private static WebhookVerifier verifier(String secret, long now) {
    return new WebhookVerifier(
        secret,
        Duration.ofSeconds(VECTORS.get("tolerance").asLong()),
        Clock.fixed(Instant.ofEpochSecond(now), ZoneOffset.UTC));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("vectors")
  void sharedVectors(String name, JsonNode vector) {
    Map<String, String> headers = new LinkedHashMap<>();
    vector.get("headers").properties().forEach(h -> headers.put(h.getKey(), h.getValue().asText()));
    String secret = vector.has("secret") ? vector.get("secret").asText() : SECRET;
    String payload = vector.get("payload").asText();
    String expect = vector.get("expect").asText();
    Throwable thrown =
        catchThrowable(() -> {
          WebhookEvent event =
              verifier(secret, vector.get("now").asLong()).verify(payload, headers);
          assertThat(event.type()).isEqualTo(Json.parse(payload).get("type").asText());
          // The same bytes and a header lookup function give the same answer.
          assertThat(
                  verifier(secret, vector.get("now").asLong())
                      .verify(payload.getBytes(StandardCharsets.UTF_8), headers::get))
              .isEqualTo(event);
        });
    if (expect.equals("valid")) {
      assertThat(thrown).as(name).isNull();
    } else {
      assertThat(thrown).as(name).isInstanceOf(WebhookVerificationException.class);
      assertThat(((WebhookVerificationException) thrown).reason().value()).isEqualTo(expect);
    }
  }

  private static final long NOW = 1_764_720_000L;
  private static final String EVENT =
      "{\"type\":\"email.delivered\",\"created_at\":\"2025-12-03T00:00:00.000Z\",\"data\":{\"email_id\":\"em_1\","
          + "\"from\":\"a@acme.com\",\"to\":[\"b@example.com\"],\"subject\":\"Hi\",\"tags\":[],\"broadcast_id\":null,"
          + "\"created_at\":\"2025-12-03T00:00:00.000Z\",\"event\":{\"smtpResponse\":\"250 OK\",\"recipients\":[\"b@example.com\"]}}}";

  private static Map<String, Object> signed(String payload) {
    Map<String, Object> headers = new LinkedHashMap<>();
    headers.put("Webhook-Id", "msg_1");
    headers.put("Webhook-Timestamp", List.of(Long.toString(NOW)));
    headers.put(
        "Webhook-Signature", new String[] {WebhookVerifier.sign(SECRET, "msg_1", NOW, payload)});
    return headers;
  }

  @Test
  void signThenVerifyGivesATypedEvent() {
    WebhookEvent event = verifier(SECRET, NOW).verify(EVENT, signed(EVENT));
    assertThat(event).isInstanceOf(EmailDeliveredEvent.class);
    EmailDeliveredEvent delivered = (EmailDeliveredEvent) event;
    assertThat(delivered.data().emailId()).isEqualTo("em_1");
    assertThat(delivered.data().broadcastId()).isEmpty();
    assertThat(delivered.data().event().smtpResponse()).hasValue("250 OK");
    assertThat(delivered.createdAt()).isEqualTo(Instant.parse("2025-12-03T00:00:00Z"));
    assertThat(delivered.toString()).contains("em_1");
    assertThat(delivered).isEqualTo(verifier(SECRET, NOW).verify(EVENT, signed(EVENT)));
    assertThat(delivered.hashCode())
        .isEqualTo(verifier(SECRET, NOW).verify(EVENT, signed(EVENT)).hashCode());
  }

  @Test
  void theClientHasAVerifyShortcut() {
    IsentClient client = IsentClient.builder().apiKey("k").build();
    long now = Instant.now().getEpochSecond();
    Map<String, String> headers =
        Map.of(
            "webhook-id", "msg_1",
            "webhook-timestamp", Long.toString(now),
            "webhook-signature", WebhookVerifier.sign(SECRET, "msg_1", now, EVENT));
    assertThat(client.webhooks().verify(EVENT, headers, SECRET))
        .isInstanceOf(EmailDeliveredEvent.class);
    assertThatThrownBy(() -> client.async().webhooks().verify(EVENT, Map.of(), SECRET))
        .isInstanceOf(WebhookVerificationException.class);
  }

  @Test
  void otherEventsAndUnknownTypes() {
    String contact =
        "{\"type\":\"contact.created\",\"created_at\":\"2025-12-03T00:00:00Z\",\"data\":{\"object\":\"contact\","
            + "\"id\":\"ct_1\",\"email\":\"amira@example.com\",\"properties\":{\"Plan_Tier\":\"pro\"}}}";
    WebhookEvent created = verifier(SECRET, NOW).verify(contact, signed(contact));
    assertThat(created).isInstanceOf(ContactCreatedEvent.class);
    assertThat(((ContactCreatedEvent) created).data().properties())
        .containsEntry("Plan_Tier", "pro");

    String unknown =
        "{\"type\":\"inbox.created\",\"created_at\":\"2025-12-03T00:00:00Z\",\"data\":{\"Id\":1}}";
    WebhookEvent event = verifier(SECRET, NOW).verify(unknown, signed(unknown));
    assertThat(event).isInstanceOf(UnknownWebhookEvent.class);
    assertThat(((UnknownWebhookEvent) event).data()).containsEntry("Id", 1);
    assertThat(event.type()).isEqualTo("inbox.created");
    assertThat(event.toString()).contains("inbox.created");
    assertThat(event).isEqualTo(verifier(SECRET, NOW).verify(unknown, signed(unknown)));

    String received =
        "{\"type\":\"email.received\",\"created_at\":\"2025-12-03T00:00:00Z\",\"data\":{\"email_id\":\"em_1\","
            + "\"from\":\"z@example.com\",\"to\":[\"s@acme.com\"],\"subject\":\"Hi\",\"attachments\":"
            + "[{\"filename\":\"a.pdf\",\"content_type\":\"application/pdf\",\"size\":\"12\"}]}}";
    EmailReceivedEvent mail =
        (EmailReceivedEvent) verifier(SECRET, NOW).verify(received, signed(received));
    assertThat(mail.data().attachments().get(0).size()).isEqualTo(12);
    assertThat(mail.data().cc()).isEmpty();
  }

  @Test
  void reasonsTheVectorsDoNotCover() {
    assertThat(
            reason(
                EVENT,
                Map.of(
                    "webhook-id", "m", "webhook-timestamp", "soon", "webhook-signature", "v1,x")))
        .isEqualTo(Reason.INVALID_TIMESTAMP);
    assertThat(
            reason(
                EVENT,
                Map.of("webhook-id", " ", "webhook-timestamp", "1", "webhook-signature", "v1,x")))
        .isEqualTo(Reason.MISSING_HEADERS);
    assertThat(reason("not json", signed("not json"))).isEqualTo(Reason.INVALID_PAYLOAD);
    assertThat(reason("[1]", signed("[1]"))).isEqualTo(Reason.INVALID_PAYLOAD);
    String badData = "{\"type\":\"email.delivered\",\"created_at\":\"yesterday\"}";
    assertThat(reason(badData, signed(badData))).isEqualTo(Reason.INVALID_PAYLOAD);
    Map<String, Object> garbled = signed(EVENT);
    garbled.put("Webhook-Signature", "v1 v1,%%% , v1,AAAA");
    assertThat(reason(EVENT, garbled)).isEqualTo(Reason.INVALID_SIGNATURE);
    Map<String, Object> dupId = signed(EVENT);
    dupId.put("Webhook-Id", new String[] {"msg_", "1"});
    assertThat(reason(EVENT, dupId)).isEqualTo(Reason.INVALID_SIGNATURE);
    Map<String, Object> dupTs = signed(EVENT);
    dupTs.put("Webhook-Timestamp", new String[] {String.valueOf(NOW), String.valueOf(NOW)});
    assertThat(reason(EVENT, dupTs)).isEqualTo(Reason.INVALID_TIMESTAMP);
    for (String secret : new String[] {"whsec_", "whsec_***", ""}) {
      assertThat(
              ((WebhookVerificationException) catchThrowable(() -> new WebhookVerifier(secret)))
                  .reason())
          .isEqualTo(Reason.INVALID_SECRET);
    }
    assertThat(Reason.TIMESTAMP_TOO_OLD.toString()).isEqualTo("timestamp_too_old");
    assertThatThrownBy(() -> new WebhookVerifier(SECRET, Duration.ofSeconds(-1)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(new WebhookVerifier(SECRET).toString()).doesNotContain(SECRET.substring(6));
  }

  @Test
  void aSecretWithoutThePrefixWorksToo() {
    WebhookVerifier bare = verifier(SECRET.substring("whsec_".length()), NOW);
    assertThat(bare.verify(EVENT, signed(EVENT))).isInstanceOf(EmailDeliveredEvent.class);
    assertThat(bare.sign("msg_1", NOW, EVENT))
        .isEqualTo(WebhookVerifier.sign(SECRET, "msg_1", NOW, EVENT));
  }

  @Test
  void multiValueHeaderLookupAndCommaJoinedAdapters() {
    WebhookVerifier v = verifier(SECRET, NOW);
    String validSig = WebhookVerifier.sign(SECRET, "msg_1", NOW, EVENT);
    String oldSig = "v1,AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    Map<String, List<String>> rotated = new LinkedHashMap<>();
    rotated.put("webhook-id", List.of("msg_1"));
    rotated.put("webhook-timestamp", List.of(Long.toString(NOW)));
    List<String> sigsWithNull = new ArrayList<>();
    sigsWithNull.add(oldSig);
    sigsWithNull.add(null);
    sigsWithNull.add(validSig);
    rotated.put("webhook-signature", sigsWithNull);
    assertThat(v.verifyHeaders(EVENT, rotated::get)).isInstanceOf(EmailDeliveredEvent.class);

    assertThat(
            ((WebhookVerificationException)
                    catchThrowable(() -> v.verifyHeaders(EVENT, name -> null)))
                .reason())
        .isEqualTo(Reason.MISSING_HEADERS);
    assertThat(
            ((WebhookVerificationException)
                    catchThrowable(() ->
                        v.verifyHeaders(
                            EVENT,
                            Map.of(
                                    "webhook-id", List.of("msg_1", "msg_2"),
                                    "webhook-timestamp", List.of(Long.toString(NOW)),
                                    "webhook-signature", List.of(validSig))
                                ::get)))
                .reason())
        .isEqualTo(Reason.INVALID_SIGNATURE);
    assertThat(
            ((WebhookVerificationException)
                    catchThrowable(() ->
                        v.verifyHeaders(
                            EVENT,
                            Map.of(
                                    "webhook-id", List.of("msg_1"),
                                    "webhook-timestamp",
                                        List.of(Long.toString(NOW), Long.toString(NOW)),
                                    "webhook-signature", List.of(validSig))
                                ::get)))
                .reason())
        .isEqualTo(Reason.INVALID_TIMESTAMP);

    assertThat(
            v.verify(
                EVENT,
                Map.of(
                        "webhook-id",
                        "msg_1",
                        "webhook-timestamp",
                        Long.toString(NOW),
                        "webhook-signature",
                        oldSig + ", " + validSig)
                    ::get))
        .isInstanceOf(EmailDeliveredEvent.class);
    assertThat(
            ((WebhookVerificationException)
                    catchThrowable(() ->
                        v.verify(
                            EVENT,
                            Map.of(
                                    "webhook-id",
                                    "msg_1, msg_2",
                                    "webhook-timestamp",
                                    Long.toString(NOW),
                                    "webhook-signature",
                                    validSig)
                                ::get)))
                .reason())
        .isEqualTo(Reason.INVALID_SIGNATURE);
    assertThat(
            ((WebhookVerificationException)
                    catchThrowable(() ->
                        v.verify(
                            EVENT,
                            Map.of(
                                    "webhook-id",
                                    "msg_1 msg_2",
                                    "webhook-timestamp",
                                    Long.toString(NOW),
                                    "webhook-signature",
                                    validSig)
                                ::get)))
                .reason())
        .isEqualTo(Reason.INVALID_SIGNATURE);
  }

  private static Reason reason(String payload, Map<String, ?> headers) {
    Throwable thrown = catchThrowable(() -> verifier(SECRET, NOW).verify(payload, headers));
    assertThat(thrown).isInstanceOf(WebhookVerificationException.class);
    return ((WebhookVerificationException) thrown).reason();
  }

  /** Small JSON helper for the tests. */
  static final class Json {
    static JsonNode parse(String text) {
      try {
        return dev.isent.internal.Json.mapper().readTree(text);
      } catch (java.io.IOException e) {
        throw new java.io.UncheckedIOException(e);
      }
    }
  }
}
