package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.isent.internal.Json;
import dev.isent.models.SandboxEmail;
import dev.isent.models.SandboxEventType;
import dev.isent.models.SimulateEmailParams;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SandboxEmailTest {
  @Test
  void simulationPreservesVariablesPreviewAndEventData() throws Exception {
    try (StubServer server = new StubServer()) {
      server.enqueue(
          json(
              200,
              "{\"id\":\"em_test_1\",\"preview\":{\"subject\":\"Hi\",\"text\":\"Hello Amira\",\"html\":null},"
                  + "\"event\":{\"type\":\"email.bounced\",\"created_at\":\"2026-12-01T12:00:00Z\",\"data\":{\"email_id\":\"em_test_1\",\"bounce\":{\"type\":\"hard\"}}}}"));
      SimulateEmailParams params =
          SimulateEmailParams.builder()
              .event(SandboxEventType.BOUNCED)
              .from("sender@example.com")
              .to(List.of("recipient@example.com"))
              .subject("Hi")
              .text("Hello {{firstName}}")
              .variables(Map.of("firstName", "Amira"))
              .build();
      SandboxEmail mail = server.client().async().emails().simulate(params).get();
      assertThat(Json.mapper().readTree(server.last().body).at("/variables/firstName").asText())
          .isEqualTo("Amira");
      assertThat(mail.id()).isEqualTo("em_test_1");
      assertThat(mail.preview().subject()).isEqualTo("Hi");
      assertThat(mail.preview().text()).contains("Hello Amira");
      assertThat(mail.preview().html()).isEmpty();
      assertThat(mail.event().type()).isEqualTo(SandboxEventType.BOUNCED);
      assertThat(mail.event().data())
          .containsEntry("email_id", "em_test_1")
          .containsEntry("bounce", Map.of("type", "hard"));
      assertThat(mail.event().createdAt()).isEqualTo(Instant.parse("2026-12-01T12:00:00Z"));
      assertThat(mail.responseInfo()).isPresent();
      assertThatThrownBy(() -> params.toBuilder().text(null).build())
          .isInstanceOf(IllegalStateException.class)
          .hasMessageContaining("html or text");
    }
  }
}
