package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.isent.models.ListReceivedEmailsParams;
import dev.isent.models.ReceivedEmail;
import dev.isent.models.ReceivedEmailDetail;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReceivedEmailTest {
  @Test
  void paginationPreservesEncodedFiltersAndTheStartingCursor() throws Exception {
    try (StubServer server = new StubServer()) {
      ListReceivedEmailsParams params =
          ListReceivedEmailsParams.builder()
              .recipient("user+support@example.com")
              .domainId("dom_1")
              .query("A&B / ?")
              .limit(1)
              .after("em_0")
              .build();
      StubServer.Response first =
          json(200, "{\"object\":\"list\",\"has_more\":true,\"data\":[{\"id\":\"em_1\"}]}");
      StubServer.Response last =
          json(200, "{\"object\":\"list\",\"has_more\":false,\"data\":[{\"id\":\"em_2\"}]}");
      server.enqueue(first).enqueue(last).enqueue(first).enqueue(last);
      IsentClient client = server.client();
      assertThat(client.receivedEmails().iterate(params))
          .extracting(ReceivedEmail::id)
          .containsExactly("em_1", "em_2");
      List<String> ids = new ArrayList<>();
      client.async().receivedEmails().iterate(params).forEach(mail -> ids.add(mail.id())).get();
      assertThat(ids).containsExactly("em_1", "em_2");
      String filter =
          "recipient=user%2Bsupport%40example.com&domain_id=dom_1&query=A%26B%20%2F%20%3F&limit=1&after=";
      assertThat(server.requests)
          .extracting(r -> r.query)
          .containsExactly(filter + "em_0", filter + "em_1", filter + "em_0", filter + "em_1");
    }
  }

  @Test
  void detailPreservesHeaderKeysAndUnavailableAttachments() throws Exception {
    try (StubServer server = new StubServer()) {
      server.enqueue(
          json(
              200,
              "{\"id\":\"em_1\",\"received_at\":\"2026-12-01T12:00:00Z\","
                  + "\"headers\":{\"X-Order-ID\":\"123\"},\"text\":\"private content\",\"html\":null,"
                  + "\"attachments\":[{\"id\":null,\"filename\":\"test.txt\",\"size\":7,\"available\":false}]}"));
      ReceivedEmailDetail mail = server.client().receivedEmails().get("em_1");
      assertThat(mail.headers()).containsEntry("X-Order-ID", "123");
      assertThat(mail.receivedAt()).isEqualTo(Instant.parse("2026-12-01T12:00:00Z"));
      assertThat(mail.text()).contains("private content");
      assertThat(mail.html()).isEmpty();
      assertThat(mail.attachments().get(0).id()).isEmpty();
      assertThat(mail.attachments().get(0).available()).isFalse();
      assertThat(mail.toString()).doesNotContain("private content", "X-Order-ID", "test.txt");
    }
  }

  @Test
  void downloadPreservesNonUtf8BytesAndResponseHeaders() throws Exception {
    try (StubServer server = new StubServer()) {
      byte[] bytes = {0, -1, 127, -128, 0};
      server.enqueue(
          new StubServer.Response(200, bytes)
              .header("Content-Type", "application/octet-stream")
              .header("Content-Disposition", "attachment; filename=invoice.pdf")
              .header("X-Request-Id", "req_1")
              .chunked());
      IsentClient client = server.client();
      AttachmentDownload download = client.receivedEmails().attachments().download("em_1", "att_1");
      assertThat(download.bytes()).isEqualTo(bytes);
      download.bytes()[0] = 42;
      assertThat(download.bytes()).isEqualTo(bytes);
      ResponseInfo info = download.responseInfo().orElseThrow();
      assertThat(info.requestId()).contains("req_1");
      assertThat(info.header("content-disposition")).contains("attachment; filename=invoice.pdf");
      server.enqueue(new StubServer.Response(200, new byte[0]));
      AttachmentDownload empty =
          client.async().receivedEmails().attachments().download("em_1", "att_2").get();
      assertThat(empty.bytes()).isEmpty();
    }
  }

  @Test
  void downloadKeepsJsonErrorsAndRetries() throws Exception {
    try (StubServer server = new StubServer()) {
      server
          .enqueue(json(503, "{}"))
          .enqueue(
              json(404, "{\"name\":\"not_found\",\"message\":\"File expired\"}")
                  .header("X-Request-Id", "req_404"));
      IsentClient client = server.client();
      assertThatThrownBy(() -> client.receivedEmails().attachments().download("em_1", "att_1"))
          .isInstanceOfSatisfying(
              IsentException.class,
              error -> {
                assertThat(error.name()).isEqualTo("not_found");
                assertThat(error.statusCode()).hasValue(404);
                assertThat(error.requestId()).contains("req_404");
              });
      assertThat(server.requests).hasSize(2);
    }
  }
}
