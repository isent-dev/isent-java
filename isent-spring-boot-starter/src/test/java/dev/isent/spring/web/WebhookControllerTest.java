package dev.isent.spring.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.isent.spring.IsentAutoConfiguration;
import dev.isent.webhooks.EmailBouncedEvent;
import dev.isent.webhooks.WebhookEvent;
import dev.isent.webhooks.WebhookVerificationException;
import dev.isent.webhooks.WebhookVerifier;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * The README's webhook endpoint, in a web slice with the starter's auto-configuration and no API
 * key: receiving webhooks needs only the signing secret.
 */
@WebMvcTest(
    controllers = WebhookControllerTest.IsentWebhookController.class,
    properties = "isent.webhook.signing-secret=" + WebhookControllerTest.SECRET)
@ImportAutoConfiguration(IsentAutoConfiguration.class)
@Import(WebhookControllerTest.IsentWebhookController.class)
class WebhookControllerTest {
  static final String SECRET = "whsec_aXNlbnQgdGVzdCB2ZWN0b3JzLCBub3QgYSByZWFsIHNlY3JldA==";
  static final List<WebhookEvent> RECEIVED = new CopyOnWriteArrayList<>();

  @RestController
  static class IsentWebhookController {
    private final WebhookVerifier verifier;

    IsentWebhookController(WebhookVerifier verifier) {
      this.verifier = verifier;
    }

    @PostMapping("/webhooks/isent")
    ResponseEntity<Void> receive(@RequestBody String body, @RequestHeader HttpHeaders headers) {
      try {
        // Spring 7's HttpHeaders is not a Map: look up all values for each header by name.
        RECEIVED.add(verifier.verifyHeaders(body, headers::get));
        return ResponseEntity.noContent().build();
      } catch (WebhookVerificationException e) {
        return ResponseEntity.badRequest().build();
      }
    }
  }

  @Autowired MockMvc mvc;

  private static final String PAYLOAD =
      "{\"type\":\"email.bounced\",\"created_at\":\"2026-12-03T00:00:00Z\",\"data\":{\"email_id\":\"em_1\","
          + "\"from\":\"a@acme.com\",\"to\":[\"b@example.com\"],\"subject\":\"Hi\",\"tags\":[],"
          + "\"broadcast_id\":null,\"created_at\":\"2026-12-03T00:00:00Z\",\"event\":{\"bounceType\":\"Permanent\"}}}";

  @Test
  void acceptsASignedWebhookAndRejectsATamperedOne() throws Exception {
    long now = System.currentTimeMillis() / 1000;
    String signature = WebhookVerifier.sign(SECRET, "msg_1", now, PAYLOAD);
    mvc.perform(
            post("/webhooks/isent")
                .content(PAYLOAD)
                .contentType("application/json")
                .header("webhook-id", "msg_1")
                .header("webhook-timestamp", Long.toString(now))
                .header("webhook-signature", signature))
        .andExpect(status().isNoContent());
    assertThat(RECEIVED).singleElement().isInstanceOf(EmailBouncedEvent.class);

    mvc.perform(
            post("/webhooks/isent")
                .content(PAYLOAD.replace("em_1", "em_2"))
                .contentType("application/json")
                .header("webhook-id", "msg_1")
                .header("webhook-timestamp", Long.toString(now))
                .header("webhook-signature", signature))
        .andExpect(status().isBadRequest());
    assertThat(RECEIVED).hasSize(1);

    // Repeated singleton headers (webhook-id, webhook-timestamp) are rejected; multiple
    // webhook-signature headers (secret rotation) verify cleanly.
    mvc.perform(
            post("/webhooks/isent")
                .content(PAYLOAD)
                .contentType("application/json")
                .header("webhook-id", "msg_1")
                .header("webhook-id", "msg_other")
                .header("webhook-timestamp", Long.toString(now))
                .header("webhook-signature", signature))
        .andExpect(status().isBadRequest());
    mvc.perform(
            post("/webhooks/isent")
                .content(PAYLOAD)
                .contentType("application/json")
                .header("webhook-id", "msg_1")
                .header("webhook-timestamp", Long.toString(now))
                .header("webhook-timestamp", Long.toString(now))
                .header("webhook-signature", signature))
        .andExpect(status().isBadRequest());
    assertThat(RECEIVED).hasSize(1);

    mvc.perform(
            post("/webhooks/isent")
                .content(PAYLOAD)
                .contentType("application/json")
                .header("webhook-id", "msg_1")
                .header("webhook-timestamp", Long.toString(now))
                .header("webhook-signature", "v1,AAAA")
                .header("webhook-signature", signature))
        .andExpect(status().isNoContent());
    assertThat(RECEIVED).hasSize(2);
  }
}
