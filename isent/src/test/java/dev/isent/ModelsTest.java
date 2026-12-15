package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;

import dev.isent.internal.Json;
import dev.isent.models.ApiKey;
import dev.isent.models.ApiKeyCreated;
import dev.isent.models.CreateApiKeyParams;
import dev.isent.models.Domain;
import dev.isent.models.DomainStatus;
import dev.isent.models.EmailDetail;
import dev.isent.models.EmailStatus;
import dev.isent.models.EventAccepted;
import dev.isent.models.Webhook;
import dev.isent.models.WebhookWithSecret;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ModelsTest {
  @Test
  void partialEventAcceptancePreservesStartedRuns() throws Exception {
    String json =
        "{\"object\":\"event\",\"event\":\"order.paid\",\"contact_id\":\"con_1\",\"limit_reached\":true,"
            + "\"runs\":[{\"object\":\"automation_run\",\"id\":\"run_1\",\"automation_id\":\"au_1\",\"status\":\"running\"}]}";
    EventAccepted event = Json.mapper().readValue(json, EventAccepted.class);
    assertThat(event.limitReached()).contains(true);
    assertThat(event.runs().get(0).id()).isEqualTo("run_1");
  }

  @Test
  void secretsAreRedactedInToStringButReachable() throws Exception {
    try (StubServer server = new StubServer()) {
      server.enqueue(
          json(
              201,
              "{\"object\":\"api_key\",\"id\":\"key_1\",\"name\":\"CI\",\"token\":\"is_live_SECRET123\"}"));
      ApiKeyCreated key =
          server.client().apiKeys().create(CreateApiKeyParams.builder().name("CI").build());
      assertThat(key.token()).isEqualTo("is_live_SECRET123");
      assertThat(key.toString()).doesNotContain("SECRET123").contains("[redacted]", "key_1");

      server.enqueue(
          json(
              201,
              "{\"object\":\"webhook\",\"id\":\"wh_1\",\"signing_secret\":\"whsec_TOPSECRET\"}"));
      WebhookWithSecret hook = server.client().webhooks().rotateSecret("wh_1");
      assertThat(hook.signingSecret()).isEqualTo("whsec_TOPSECRET");
      assertThat(hook.toString()).doesNotContain("TOPSECRET").contains("[redacted]");

      // Concatenation, String.valueOf, a base-typed reference and a collection all go through
      // toString().
      ApiKey asBase = key;
      assertThat("" + key + String.valueOf(asBase) + java.util.Collections.singletonList(key))
          .doesNotContain("SECRET123");
      Webhook hookAsBase = hook;
      assertThat(hookAsBase + " " + Map.of("hook", hook)).doesNotContain("TOPSECRET");

      // JSON keeps the real values: callers store them.
      assertThat(Json.mapper().writeValueAsString(key)).contains("is_live_SECRET123");
      assertThat(Json.mapper().writeValueAsString(hook)).contains("whsec_TOPSECRET");
    }
  }

  @Test
  void theClientNeverPrintsTheApiKey() {
    // The builder, the async client and the services keep Object's identity toString().
    IsentClient client = IsentClient.builder().apiKey("is_test_SUPERSECRET").build();
    assertThat(client.toString()).isEqualTo("IsentClient").doesNotContain("SUPERSECRET");
  }

  @Test
  void unknownEnumValuesAndPropertiesAreTolerated() throws Exception {
    Domain domain =
        Json.mapper()
            .readValue(
                "{\"id\":\"dom_1\",\"status\":\"quarantined\",\"brand_new_field\":1,\"records\":[]}",
                Domain.class);
    assertThat(domain.status()).isEqualTo(DomainStatus.UNKNOWN);
    assertThat(DomainStatus.fromValue("verified")).isEqualTo(DomainStatus.VERIFIED);
    assertThat(EmailStatus.fromValue(null)).isEqualTo(EmailStatus.UNKNOWN);
  }

  @Test
  void freeFormMapsKeepTheirKeysAndModelsCompareByValue() throws Exception {
    String body =
        "{\"object\":\"email\",\"id\":\"em_1\",\"to\":[\"a@example.com\"],\"status\":\"sent\","
            + "\"events\":[{\"type\":\"delivered\",\"occurred_at\":\"2026-12-03T10:00:00Z\","
            + "\"data\":{\"smtpResponse\":\"250\",\"X-Custom\":true}}],\"html\":null}";
    EmailDetail a = Json.mapper().readValue(body, EmailDetail.class);
    EmailDetail b = Json.mapper().readValue(body, EmailDetail.class);
    assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
    assertThat(a.events().get(0).data()).isEqualTo(Map.of("smtpResponse", "250", "X-Custom", true));
    assertThat(a.html()).isEmpty();
    assertThat(a.cc()).isEmpty();
    assertThat(a.toString()).contains("em_1");
    assertThat(a.responseInfo()).isEmpty();
  }
}
