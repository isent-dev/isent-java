package dev.isent;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import dev.isent.internal.Json;
import dev.isent.models.AddSegmentContactsParams;
import dev.isent.models.ApiKeyMode;
import dev.isent.models.ApiKeyPermission;
import dev.isent.models.BatchEmailParams;
import dev.isent.models.CreateApiKeyParams;
import dev.isent.models.CreateBroadcastParams;
import dev.isent.models.CreateContactParams;
import dev.isent.models.CreateDomainParams;
import dev.isent.models.CreateSegmentParams;
import dev.isent.models.CreateSuppressionParams;
import dev.isent.models.CreateTemplateParams;
import dev.isent.models.CreateTopicParams;
import dev.isent.models.CreateWebhookParams;
import dev.isent.models.DefaultSubscription;
import dev.isent.models.ListContactsParams;
import dev.isent.models.ListParams;
import dev.isent.models.ListSuppressionsParams;
import dev.isent.models.SandboxEventType;
import dev.isent.models.SendBroadcastParams;
import dev.isent.models.SendEmailParams;
import dev.isent.models.SendEventParams;
import dev.isent.models.SimulateEmailParams;
import dev.isent.models.SuppressionReason;
import dev.isent.models.TemplateVariable;
import dev.isent.models.TemplateVariableType;
import dev.isent.models.TestWebhookParams;
import dev.isent.models.TlsMode;
import dev.isent.models.TopicSubscription;
import dev.isent.models.TopicVisibility;
import dev.isent.models.UpdateBroadcastParams;
import dev.isent.models.UpdateContactParams;
import dev.isent.models.UpdateDomainParams;
import dev.isent.models.UpdateEmailParams;
import dev.isent.models.UpdateSegmentParams;
import dev.isent.models.UpdateTemplateParams;
import dev.isent.models.UpdateTopicParams;
import dev.isent.models.UpdateWebhookParams;
import dev.isent.models.WebhookStatus;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Every operation, blocking and asynchronous: the method, path, query and body on the wire. */
class OperationsTest {
  private static StubServer server;
  private static IsentClient client;

  @BeforeAll
  static void start() throws Exception {
    server = new StubServer();
    client = server.client();
  }

  @AfterAll
  static void stop() {
    server.close();
  }

  private static final class Case {
    final String operation;
    final Consumer<IsentClient> sync;
    final Function<IsentAsyncClient, java.util.concurrent.CompletableFuture<?>> async;
    final String method;
    final String path;
    final String query;
    final String body;

    Case(
        String operation,
        Consumer<IsentClient> sync,
        Function<IsentAsyncClient, java.util.concurrent.CompletableFuture<?>> async,
        String method,
        String path,
        String query,
        String body) {
      this.operation = operation;
      this.sync = sync;
      this.async = async;
      this.method = method;
      this.path = path;
      this.query = query;
      this.body = body;
    }

    @Override
    public String toString() {
      return operation;
    }
  }

  private static Case op(
      String operation,
      Consumer<IsentClient> sync,
      Function<IsentAsyncClient, java.util.concurrent.CompletableFuture<?>> async,
      String method,
      String path) {
    return new Case(operation, sync, async, method, path, null, null);
  }

  private static Case op(
      String operation,
      Consumer<IsentClient> sync,
      Function<IsentAsyncClient, java.util.concurrent.CompletableFuture<?>> async,
      String method,
      String path,
      String query,
      String body) {
    return new Case(operation, sync, async, method, path, query, body);
  }

  static final SendEmailParams EMAIL =
      SendEmailParams.builder()
          .from("Acme <hello@mail.acme.com>")
          .to("amira@example.com")
          .subject("Hi")
          .html("<p>Hi</p>")
          .build();
  static final BatchEmailParams BATCH_EMAIL =
      BatchEmailParams.builder()
          .from("Acme <hello@mail.acme.com>")
          .to("amira@example.com")
          .subject("Hi")
          .html("<p>Hi</p>")
          .build();
  static final String EMAIL_JSON =
      "{\"from\":\"Acme <hello@mail.acme.com>\",\"to\":[\"amira@example.com\"],\"subject\":\"Hi\",\"html\":\"<p>Hi</p>\"}";

  static Stream<Arguments> cases() {
    SimulateEmailParams simulation =
        SimulateEmailParams.builder()
            .from("sender@example.com")
            .to("recipient@example.com")
            .subject("Hi")
            .text("Hello")
            .event(SandboxEventType.RECEIVED)
            .build();
    ListParams page = ListParams.builder().limit(10).after("x_1").build();
    CreateDomainParams createDomain =
        CreateDomainParams.builder()
            .name("mail.acme.com")
            .region("us-east-1")
            .openTracking(true)
            .tls(TlsMode.OPPORTUNISTIC)
            .build();
    UpdateDomainParams updateDomain =
        UpdateDomainParams.builder()
            .tls(TlsMode.ENFORCED)
            .trackingSubdomain(null)
            .dedicatedIpId(null)
            .build();
    CreateApiKeyParams createKey =
        CreateApiKeyParams.builder()
            .name("CI")
            .permission(ApiKeyPermission.SENDING_ACCESS)
            .mode(ApiKeyMode.TEST)
            .build();
    CreateContactParams createContact =
        CreateContactParams.builder()
            .email("amira@example.com")
            .property("plan_tier", "pro")
            .topic(TopicSubscription.subscribe("top_1"))
            .segmentIds(Collections.singletonList("seg_1"))
            .build();
    UpdateContactParams updateContact =
        UpdateContactParams.builder().lastName(null).unsubscribed(true).build();
    List<TopicSubscription> topicChanges =
        Collections.singletonList(TopicSubscription.unsubscribe("top_1"));
    CreateSegmentParams createSegment =
        CreateSegmentParams.builder().name("VIP").filter(Map.of("plan", "pro")).build();
    UpdateSegmentParams updateSegment = UpdateSegmentParams.builder().filter(null).build();
    AddSegmentContactsParams addContacts =
        AddSegmentContactsParams.builder()
            .contactIds(Collections.singletonList("ct_1"))
            .emails(Collections.singletonList("zoe@example.com"))
            .build();
    CreateTopicParams createTopic =
        CreateTopicParams.builder()
            .name("News")
            .defaultSubscription(DefaultSubscription.OPT_OUT)
            .visibility(TopicVisibility.PUBLIC)
            .build();
    UpdateTopicParams updateTopic = UpdateTopicParams.builder().description(null).build();
    CreateBroadcastParams createBroadcast =
        CreateBroadcastParams.builder()
            .name("Launch")
            .segmentId("seg_1")
            .subject("We launched")
            .build();
    UpdateBroadcastParams updateBroadcast =
        UpdateBroadcastParams.builder().previewText("Big news").topicId(null).from(null).build();
    SendBroadcastParams sendBroadcast =
        SendBroadcastParams.builder().scheduledAt("in 1 hour").build();
    CreateTemplateParams createTemplate =
        CreateTemplateParams.builder()
            .name("Welcome")
            .alias("welcome")
            .variable(TemplateVariable.of("first_name", TemplateVariableType.STRING, "there"))
            .build();
    UpdateTemplateParams updateTemplate =
        UpdateTemplateParams.builder().replyTo(null).text("Hi").build();
    SendEventParams event =
        SendEventParams.builder().event("order.paid").email("amira@example.com").build();
    CreateWebhookParams createWebhook =
        CreateWebhookParams.builder()
            .url("https://acme.com/hooks")
            .events(Arrays.asList("email.delivered", "email.bounced"))
            .build();
    UpdateWebhookParams updateWebhook =
        UpdateWebhookParams.builder().status(WebhookStatus.DISABLED).description(null).build();
    TestWebhookParams testWebhook = TestWebhookParams.builder().event("email.sent").build();
    CreateSuppressionParams createSuppression =
        CreateSuppressionParams.builder().email("zoe@example.com").detail("phone").build();
    ListContactsParams contactsPage =
        ListContactsParams.builder().search("amira").segmentId("seg_1").limit(5).build();
    ListSuppressionsParams suppressionsPage =
        ListSuppressionsParams.builder().reason(SuppressionReason.BOUNCE).search("zoe").build();

    return Stream.of(
            op(
                "emails.simulate",
                c -> c.emails().simulate(simulation),
                a -> a.emails().simulate(simulation),
                "POST",
                "/v1/sandbox/emails",
                null,
                "{\"from\":\"sender@example.com\",\"to\":[\"recipient@example.com\"],\"subject\":\"Hi\",\"text\":\"Hello\",\"event\":\"email.received\"}"),
            op(
                "emails.send",
                c -> c.emails().send(EMAIL),
                a -> a.emails().send(EMAIL),
                "POST",
                "/v1/emails",
                null,
                EMAIL_JSON),
            op(
                "emails.batch",
                c -> c.emails().batch(List.of(BATCH_EMAIL, BATCH_EMAIL)),
                a -> a.emails().batch(List.of(BATCH_EMAIL, BATCH_EMAIL)),
                "POST",
                "/v1/emails/batch",
                null,
                "[" + EMAIL_JSON + "," + EMAIL_JSON + "]"),
            op(
                "emails.list",
                c -> c.emails().list(page),
                a -> a.emails().list(page),
                "GET",
                "/v1/emails",
                "limit=10&after=x_1",
                null),
            op(
                "emails.list (no params)",
                c -> c.emails().list(),
                a -> a.emails().list(),
                "GET",
                "/v1/emails"),
            op(
                "emails.get",
                c -> c.emails().get("em_1"),
                a -> a.emails().get("em_1"),
                "GET",
                "/v1/emails/em_1"),
            op(
                "receivedEmails.list",
                c -> c.receivedEmails().list(),
                a -> a.receivedEmails().list(),
                "GET",
                "/v1/received-emails"),
            op(
                "receivedEmails.get",
                c -> c.receivedEmails().get("em_1/?"),
                a -> a.receivedEmails().get("em_1/?"),
                "GET",
                "/v1/received-emails/em_1%2F%3F"),
            op(
                "receivedEmails.attachments.download",
                c -> c.receivedEmails().attachments().download("em_1/", "att_1#?"),
                a -> a.receivedEmails().attachments().download("em_1/", "att_1#?"),
                "GET",
                "/v1/received-emails/em_1%2F/attachments/att_1%23%3F"),
            op(
                "emails.update",
                c ->
                    c.emails()
                        .update(
                            "em_1", UpdateEmailParams.builder().scheduledAt("in 1 hour").build()),
                a ->
                    a.emails()
                        .update(
                            "em_1", UpdateEmailParams.builder().scheduledAt("in 1 hour").build()),
                "PATCH",
                "/v1/emails/em_1",
                null,
                "{\"scheduled_at\":\"in 1 hour\"}"),
            op(
                "emails.cancel",
                c -> c.emails().cancel("em_1"),
                a -> a.emails().cancel("em_1"),
                "POST",
                "/v1/emails/em_1/cancel"),
            op(
                "domains.list",
                c -> c.domains().list(),
                a -> a.domains().list(),
                "GET",
                "/v1/domains"),
            op(
                "domains.create",
                c -> c.domains().create(createDomain),
                a -> a.domains().create(createDomain),
                "POST",
                "/v1/domains",
                null,
                "{\"name\":\"mail.acme.com\",\"region\":\"us-east-1\",\"open_tracking\":true,\"tls\":\"opportunistic\"}"),
            op(
                "domains.get",
                c -> c.domains().get("dom_1"),
                a -> a.domains().get("dom_1"),
                "GET",
                "/v1/domains/dom_1"),
            op(
                "domains.update",
                c -> c.domains().update("dom_1", updateDomain),
                a -> a.domains().update("dom_1", updateDomain),
                "PATCH",
                "/v1/domains/dom_1",
                null,
                "{\"tls\":\"enforced\",\"tracking_subdomain\":null,\"dedicated_ip_id\":null}"),
            op(
                "domains.delete",
                c -> c.domains().delete("dom_1"),
                a -> a.domains().delete("dom_1"),
                "DELETE",
                "/v1/domains/dom_1"),
            op(
                "domains.verify",
                c -> c.domains().verify("dom_1"),
                a -> a.domains().verify("dom_1"),
                "POST",
                "/v1/domains/dom_1/verify"),
            op(
                "apiKeys.list",
                c -> c.apiKeys().list(),
                a -> a.apiKeys().list(),
                "GET",
                "/v1/api-keys"),
            op(
                "apiKeys.create",
                c -> c.apiKeys().create(createKey),
                a -> a.apiKeys().create(createKey),
                "POST",
                "/v1/api-keys",
                null,
                "{\"name\":\"CI\",\"permission\":\"sending_access\",\"mode\":\"test\"}"),
            op(
                "apiKeys.delete",
                c -> c.apiKeys().delete("key_1"),
                a -> a.apiKeys().delete("key_1"),
                "DELETE",
                "/v1/api-keys/key_1"),
            op(
                "contacts.list",
                c -> c.contacts().list(contactsPage),
                a -> a.contacts().list(contactsPage),
                "GET",
                "/v1/contacts",
                "search=amira&segment_id=seg_1&limit=5",
                null),
            op(
                "contacts.create",
                c -> c.contacts().create(createContact),
                a -> a.contacts().create(createContact),
                "POST",
                "/v1/contacts",
                null,
                "{\"email\":\"amira@example.com\",\"properties\":{\"plan_tier\":\"pro\"},\"topics\":[{\"id\":\"top_1\",\"subscribed\":true}],\"segment_ids\":[\"seg_1\"]}"),
            op(
                "contacts.get (by email)",
                c -> c.contacts().get("amira+news@example.com"),
                a -> a.contacts().get("amira+news@example.com"),
                "GET",
                "/v1/contacts/amira+news@example.com"),
            op(
                "contacts.update",
                c -> c.contacts().update("ct_1", updateContact),
                a -> a.contacts().update("ct_1", updateContact),
                "PATCH",
                "/v1/contacts/ct_1",
                null,
                "{\"last_name\":null,\"unsubscribed\":true}"),
            op(
                "contacts.delete",
                c -> c.contacts().delete("ct_1"),
                a -> a.contacts().delete("ct_1"),
                "DELETE",
                "/v1/contacts/ct_1"),
            op(
                "contacts.topics.list",
                c -> c.contacts().topics().list("ct_1"),
                a -> a.contacts().topics().list("ct_1"),
                "GET",
                "/v1/contacts/ct_1/topics"),
            op(
                "contacts.topics.update",
                c -> c.contacts().topics().update("ct_1", topicChanges),
                a -> a.contacts().topics().update("ct_1", topicChanges),
                "PATCH",
                "/v1/contacts/ct_1/topics",
                null,
                "[{\"id\":\"top_1\",\"subscribed\":false}]"),
            op(
                "segments.list",
                c -> c.segments().list(),
                a -> a.segments().list(),
                "GET",
                "/v1/segments"),
            op(
                "segments.create",
                c -> c.segments().create(createSegment),
                a -> a.segments().create(createSegment),
                "POST",
                "/v1/segments",
                null,
                "{\"name\":\"VIP\",\"filter\":{\"plan\":\"pro\"}}"),
            op(
                "segments.get",
                c -> c.segments().get("seg_1"),
                a -> a.segments().get("seg_1"),
                "GET",
                "/v1/segments/seg_1"),
            op(
                "segments.update",
                c -> c.segments().update("seg_1", updateSegment),
                a -> a.segments().update("seg_1", updateSegment),
                "PATCH",
                "/v1/segments/seg_1",
                null,
                "{\"filter\":null}"),
            op(
                "segments.delete",
                c -> c.segments().delete("seg_1"),
                a -> a.segments().delete("seg_1"),
                "DELETE",
                "/v1/segments/seg_1"),
            op(
                "segments.contacts.add",
                c -> c.segments().contacts().add("seg_1", addContacts),
                a -> a.segments().contacts().add("seg_1", addContacts),
                "POST",
                "/v1/segments/seg_1/contacts",
                null,
                "{\"contact_ids\":[\"ct_1\"],\"emails\":[\"zoe@example.com\"]}"),
            op(
                "segments.contacts.remove",
                c -> c.segments().contacts().remove("seg_1", "ct_1"),
                a -> a.segments().contacts().remove("seg_1", "ct_1"),
                "DELETE",
                "/v1/segments/seg_1/contacts/ct_1"),
            op("topics.list", c -> c.topics().list(), a -> a.topics().list(), "GET", "/v1/topics"),
            op(
                "topics.create",
                c -> c.topics().create(createTopic),
                a -> a.topics().create(createTopic),
                "POST",
                "/v1/topics",
                null,
                "{\"name\":\"News\",\"default_subscription\":\"opt_out\",\"visibility\":\"public\"}"),
            op(
                "topics.get",
                c -> c.topics().get("top_1"),
                a -> a.topics().get("top_1"),
                "GET",
                "/v1/topics/top_1"),
            op(
                "topics.update",
                c -> c.topics().update("top_1", updateTopic),
                a -> a.topics().update("top_1", updateTopic),
                "PATCH",
                "/v1/topics/top_1",
                null,
                "{\"description\":null}"),
            op(
                "topics.delete",
                c -> c.topics().delete("top_1"),
                a -> a.topics().delete("top_1"),
                "DELETE",
                "/v1/topics/top_1"),
            op(
                "broadcasts.list",
                c -> c.broadcasts().list(page),
                a -> a.broadcasts().list(page),
                "GET",
                "/v1/broadcasts",
                "limit=10&after=x_1",
                null),
            op(
                "broadcasts.create",
                c -> c.broadcasts().create(createBroadcast),
                a -> a.broadcasts().create(createBroadcast),
                "POST",
                "/v1/broadcasts",
                null,
                "{\"name\":\"Launch\",\"segment_id\":\"seg_1\",\"subject\":\"We launched\"}"),
            op(
                "broadcasts.get",
                c -> c.broadcasts().get("bc_1"),
                a -> a.broadcasts().get("bc_1"),
                "GET",
                "/v1/broadcasts/bc_1"),
            op(
                "broadcasts.update",
                c -> c.broadcasts().update("bc_1", updateBroadcast),
                a -> a.broadcasts().update("bc_1", updateBroadcast),
                "PATCH",
                "/v1/broadcasts/bc_1",
                null,
                "{\"preview_text\":\"Big news\",\"topic_id\":null,\"from\":null}"),
            op(
                "broadcasts.delete",
                c -> c.broadcasts().delete("bc_1"),
                a -> a.broadcasts().delete("bc_1"),
                "DELETE",
                "/v1/broadcasts/bc_1"),
            op(
                "broadcasts.cancel",
                c -> c.broadcasts().cancel("bc_1"),
                a -> a.broadcasts().cancel("bc_1"),
                "POST",
                "/v1/broadcasts/bc_1/cancel"),
            op(
                "broadcasts.send (now)",
                c -> c.broadcasts().send("bc_1"),
                a -> a.broadcasts().send("bc_1"),
                "POST",
                "/v1/broadcasts/bc_1/send",
                null,
                ""),
            op(
                "broadcasts.send (scheduled)",
                c -> c.broadcasts().send("bc_1", sendBroadcast),
                a -> a.broadcasts().send("bc_1", sendBroadcast),
                "POST",
                "/v1/broadcasts/bc_1/send",
                null,
                "{\"scheduled_at\":\"in 1 hour\"}"),
            op(
                "templates.list",
                c -> c.templates().list(),
                a -> a.templates().list(),
                "GET",
                "/v1/templates"),
            op(
                "templates.create",
                c -> c.templates().create(createTemplate),
                a -> a.templates().create(createTemplate),
                "POST",
                "/v1/templates",
                null,
                "{\"name\":\"Welcome\",\"alias\":\"welcome\",\"variables\":[{\"key\":\"first_name\",\"type\":\"string\",\"fallback\":\"there\"}]}"),
            op(
                "templates.get",
                c -> c.templates().get("welcome"),
                a -> a.templates().get("welcome"),
                "GET",
                "/v1/templates/welcome"),
            op(
                "templates.update",
                c -> c.templates().update("welcome", updateTemplate),
                a -> a.templates().update("welcome", updateTemplate),
                "PATCH",
                "/v1/templates/welcome",
                null,
                "{\"reply_to\":null,\"text\":\"Hi\"}"),
            op(
                "templates.delete",
                c -> c.templates().delete("welcome"),
                a -> a.templates().delete("welcome"),
                "DELETE",
                "/v1/templates/welcome"),
            op(
                "templates.publish",
                c -> c.templates().publish("welcome"),
                a -> a.templates().publish("welcome"),
                "POST",
                "/v1/templates/welcome/publish"),
            op(
                "events.send",
                c -> c.events().send(event),
                a -> a.events().send(event),
                "POST",
                "/v1/events",
                null,
                "{\"event\":\"order.paid\",\"email\":\"amira@example.com\"}"),
            op(
                "webhooks.list",
                c -> c.webhooks().list(),
                a -> a.webhooks().list(),
                "GET",
                "/v1/webhooks"),
            op(
                "webhooks.create",
                c -> c.webhooks().create(createWebhook),
                a -> a.webhooks().create(createWebhook),
                "POST",
                "/v1/webhooks",
                null,
                "{\"url\":\"https://acme.com/hooks\",\"events\":[\"email.delivered\",\"email.bounced\"]}"),
            op(
                "webhooks.get",
                c -> c.webhooks().get("wh_1"),
                a -> a.webhooks().get("wh_1"),
                "GET",
                "/v1/webhooks/wh_1"),
            op(
                "webhooks.update",
                c -> c.webhooks().update("wh_1", updateWebhook),
                a -> a.webhooks().update("wh_1", updateWebhook),
                "PATCH",
                "/v1/webhooks/wh_1",
                null,
                "{\"status\":\"disabled\",\"description\":null}"),
            op(
                "webhooks.delete",
                c -> c.webhooks().delete("wh_1"),
                a -> a.webhooks().delete("wh_1"),
                "DELETE",
                "/v1/webhooks/wh_1"),
            op(
                "webhooks.rotateSecret",
                c -> c.webhooks().rotateSecret("wh_1"),
                a -> a.webhooks().rotateSecret("wh_1"),
                "POST",
                "/v1/webhooks/wh_1/rotate-secret"),
            op(
                "webhooks.deliveries.list",
                c -> c.webhooks().deliveries().list("wh_1", page),
                a -> a.webhooks().deliveries().list("wh_1", page),
                "GET",
                "/v1/webhooks/wh_1/deliveries",
                "limit=10&after=x_1",
                null),
            op(
                "webhooks.deliveries.replay",
                c -> c.webhooks().deliveries().replay("wh_1", "whd_1"),
                a -> a.webhooks().deliveries().replay("wh_1", "whd_1"),
                "POST",
                "/v1/webhooks/wh_1/deliveries/whd_1/replay"),
            op(
                "webhooks.test (default)",
                c -> c.webhooks().test("wh_1"),
                a -> a.webhooks().test("wh_1"),
                "POST",
                "/v1/webhooks/wh_1/test",
                null,
                ""),
            op(
                "webhooks.test (with event)",
                c -> c.webhooks().test("wh_1", testWebhook),
                a -> a.webhooks().test("wh_1", testWebhook),
                "POST",
                "/v1/webhooks/wh_1/test",
                null,
                "{\"event\":\"email.sent\"}"),
            op(
                "suppressions.list",
                c -> c.suppressions().list(suppressionsPage),
                a -> a.suppressions().list(suppressionsPage),
                "GET",
                "/v1/suppressions",
                "reason=bounce&search=zoe",
                null),
            op(
                "suppressions.create",
                c -> c.suppressions().create(createSuppression),
                a -> a.suppressions().create(createSuppression),
                "POST",
                "/v1/suppressions",
                null,
                "{\"email\":\"zoe@example.com\",\"detail\":\"phone\"}"),
            op(
                "suppressions.delete",
                c -> c.suppressions().delete("zoe@example.com"),
                a -> a.suppressions().delete("zoe@example.com"),
                "DELETE",
                "/v1/suppressions/zoe@example.com"))
        .map(Arguments::of);
  }

  @ParameterizedTest(name = "{0} (blocking)")
  @MethodSource("cases")
  void blocking(Case c) throws Exception {
    c.sync.accept(client);
    check(c);
  }

  @ParameterizedTest(name = "{0} (async)")
  @MethodSource("cases")
  void async(Case c) throws Exception {
    c.async.apply(client.async()).get();
    check(c);
  }

  private static void check(Case c) throws Exception {
    StubServer.Request request = server.last();
    assertThat(request.method).isEqualTo(c.method);
    assertThat(request.path).isEqualTo(c.path);
    assertThat(request.query).isEqualTo(c.query);
    if (c.body == null || c.body.isEmpty()) {
      assertThat(request.body).isEmpty();
      assertThat(request.header("content-type")).isNull();
    } else {
      JsonNode expected = Json.mapper().readTree(c.body);
      assertThat(Json.mapper().readTree(request.body)).isEqualTo(expected);
      assertThat(request.header("content-type")).isEqualTo("application/json");
    }
    assertThat(request.header("authorization")).isEqualTo("Bearer is_test_key");
    assertThat(request.header("accept"))
        .isEqualTo(
            c.operation.equals("receivedEmails.attachments.download")
                ? "application/octet-stream"
                : "application/json");
    assertThat(request.header("user-agent")).isEqualTo("isent-java/" + IsentClient.VERSION);
    boolean idempotent =
        c.operation.equals("emails.send")
            || c.operation.equals("emails.batch")
            || c.operation.equals("events.send");
    assertThat(request.count("idempotency-key")).isEqualTo(idempotent ? 1 : 0);
  }
}
