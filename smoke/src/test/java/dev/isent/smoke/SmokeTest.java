package dev.isent.smoke;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

final class SmokeTest {
  @Test
  void smokeMailboxConformanceVectors() throws Exception {
    Path file = Path.of("..", "tests", "contract", "smoke-mailbox-vectors.json");
    JsonNode vectors = new ObjectMapper().readTree(Files.readString(file));
    assertFalse(vectors.isEmpty());
    for (JsonNode entry : vectors) {
      String input = entry.get("input").asText();
      String expected = entry.get("expected").asText();
      assertEquals(expected, Smoke.extractMailbox(input), input);
    }
    Path listFile =
        Path.of("..", "tests", "contract", "smoke-recipient-list-vectors.json");
    JsonNode listVectors = new ObjectMapper().readTree(Files.readString(listFile));
    assertFalse(listVectors.isEmpty());
    for (JsonNode entry : listVectors) {
      ArrayList<String> recipients = new ArrayList<>();
      for (JsonNode r : entry.get("recipients")) {
        recipients.add(r.asText());
      }
      String to = entry.get("to").asText();
      boolean expected = entry.get("expected").asBoolean();
      assertEquals(expected, Smoke.hasExpectedRecipient(recipients, to), entry.toString());
    }
    assertFalse(
        Smoke.hasExpectedRecipient(Arrays.asList("smoke@example.com", null), "smoke@example.com"));
    assertFalse(
        Smoke.hasExpectedRecipient(Arrays.asList(null, "smoke@example.com"), "smoke@example.com"));
    assertFalse(
        Smoke.hasExpectedRecipient(
            Arrays.asList("smoke@example.com", "\"\uD800\"@example.com"), "smoke@example.com"));
    assertFalse(
        Smoke.hasExpectedRecipient(
            Arrays.asList("\"\uD800\"@example.com", "smoke@example.com"), "smoke@example.com"));
  }
}
