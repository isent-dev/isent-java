package dev.isent;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.isent.internal.Json;
import dev.isent.models.Page;
import dev.isent.webhooks.UnknownWebhookEvent;
import dev.isent.webhooks.WebhookEvent;
import dev.isent.webhooks.WebhookEventTypes;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Fails when the spec has something the SDK does not: an operation, a request or response property,
 * a query parameter, an enum value or a webhook event. Spec drift breaks CI here.
 */
class SpecCoverageTest {
  /** Response schemas and the SDK type each one reads into. */
  static Stream<String> responseSchemas() {
    List<String> names = new ArrayList<>();
    Spec.schemas()
        .fieldNames()
        .forEachRemaining(name -> {
          if (!name.equals("ApiError")
              && !name.equals("AttachmentDownload")
              && !name.equals("SendEmailRequest")
              && !name.equals("WebhookEvent")) {
            names.add(name);
          }
        });
    return names.stream();
  }

  static JavaType javaType(String schema) throws ClassNotFoundException {
    if (schema.endsWith("List")) {
      String item =
          Spec.resolve(Spec.schemas().get(schema).path("properties").path("data").path("items"))
              .toString();
      String ref =
          Spec.schemas()
              .get(schema)
              .path("properties")
              .path("data")
              .path("items")
              .path("$ref")
              .asText();
      assertThat(ref).as("%s items %s", schema, item).isNotEmpty();
      Class<?> itemClass = modelClass(ref.substring(ref.lastIndexOf('/') + 1));
      return Json.mapper().getTypeFactory().constructParametricType(Page.class, itemClass);
    }
    return Json.mapper().getTypeFactory().constructType(modelClass(schema));
  }

  static Class<?> modelClass(String schema) throws ClassNotFoundException {
    String pkg =
        schema.endsWith("Event") && !schema.equals("EmailEvent")
            ? "dev.isent.webhooks."
            : "dev.isent.models.";
    return Class.forName(pkg + schema);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("responseSchemas")
  void everyResponsePropertyAndEnumValueRoundTrips(String schema) throws Exception {
    JavaType type = javaType(schema);
    int variants = 1;
    for (JsonNode value : enumsOf(Spec.schemas().get(schema), new ArrayList<>())) {
      variants = Math.max(variants, value.size());
    }
    for (int i = 0; i < variants; i++) {
      JsonNode sample = Spec.sample(Spec.schemas().get(schema), i);
      Object model = Json.mapper().readValue(Json.mapper().writeValueAsBytes(sample), type);
      JsonNode back = Json.mapper().valueToTree(model);
      assertThat(Spec.sameJson(back, sample))
          .as("%s (variant %d) read and written back:%n%s%nfrom%n%s", schema, i, back, sample)
          .isTrue();
    }
  }

  private static List<JsonNode> enumsOf(JsonNode schema, List<JsonNode> seen) {
    JsonNode s = Spec.resolve(schema);
    if (s.has("enum")) {
      seen.add(s.get("enum"));
    }
    s.path("properties").forEach(p -> enumsOf(p, seen));
    if (s.has("items")) {
      enumsOf(s.get("items"), seen);
    }
    for (String key : new String[] {"anyOf", "oneOf"}) {
      s.path(key).forEach(o -> enumsOf(o, seen));
    }
    return seen;
  }

  @Test
  void attachmentDownloadIsBinary() {
    JsonNode response =
        Spec.SPEC
            .path("paths")
            .path("/received-emails/{id}/attachments/{attachment_id}")
            .path("get")
            .path("responses")
            .path("200")
            .path("content")
            .path("application/octet-stream")
            .path("schema");
    assertThat(response.path("$ref").asText()).isEqualTo("#/components/schemas/AttachmentDownload");
    assertThat(Spec.resolve(response).path("format").asText()).isEqualTo("binary");
  }

  @Test
  void everyWebhookEventIsTyped() throws Exception {
    List<String> spec = new ArrayList<>();
    Spec.SPEC.path("webhooks").fieldNames().forEachRemaining(spec::add);
    assertThat(WebhookEventTypes.ALL).containsExactlyInAnyOrderElementsOf(spec);
    assertThat(spec).hasSize(17);
    for (String name : spec) {
      JsonNode body =
          Spec.resolve(
              Spec.SPEC
                  .path("webhooks")
                  .path(name)
                  .path("post")
                  .path("requestBody")
                  .path("content")
                  .path("application/json")
                  .path("schema"));
      ObjectNode sample = (ObjectNode) Spec.sample(body, 0);
      WebhookEvent event = Json.mapper().treeToValue(sample, WebhookEvent.class);
      assertThat(event).as(name).isNotInstanceOf(UnknownWebhookEvent.class);
      assertThat(event.type()).isEqualTo(name);
      JsonNode back = Json.mapper().valueToTree(event);
      assertThat(Spec.sameJson(back, sample)).as("%s:%n%s%nfrom%n%s", name, back, sample).isTrue();
    }
  }

  @Test
  void everyOperationIsOnBothClients() throws Exception {
    List<Map.Entry<String, JsonNode>> operations = Spec.operations();
    assertThat(operations).hasSize(64);
    List<String> missing = new ArrayList<>();
    for (Map.Entry<String, JsonNode> operation : operations) {
      for (Class<?> client : new Class<?>[] {IsentClient.class, IsentAsyncClient.class}) {
        if (!resolves(client, operation.getKey().split("\\."))) {
          missing.add(client.getSimpleName() + ": " + operation.getKey());
        }
      }
    }
    assertThat(missing).isEmpty();
  }

  private static boolean resolves(Class<?> start, String[] path) {
    Class<?> current = start;
    for (int i = 0; i < path.length; i++) {
      Method found = null;
      for (Method method : current.getMethods()) {
        if (method.getName().equals(path[i])
            && (i < path.length - 1 ? method.getParameterCount() == 0 : true)) {
          found = method;
        }
      }
      if (found == null) {
        return false;
      }
      current = found.getReturnType();
    }
    return true;
  }

  /** The params class for each request body. */
  static final Map<String, String> BODIES =
      Map.ofEntries(
          Map.entry("apiKeys.create", "CreateApiKeyParams"),
          Map.entry("broadcasts.create", "CreateBroadcastParams"),
          Map.entry("broadcasts.update", "UpdateBroadcastParams"),
          Map.entry("broadcasts.send", "SendBroadcastParams"),
          Map.entry("contacts.create", "CreateContactParams"),
          Map.entry("contacts.update", "UpdateContactParams"),
          Map.entry("contacts.topics.update", "TopicSubscription"),
          Map.entry("domains.create", "CreateDomainParams"),
          Map.entry("domains.update", "UpdateDomainParams"),
          Map.entry("emails.send", "SendEmailParams"),
          Map.entry("emails.simulate", "SimulateEmailParams"),
          Map.entry("emails.batch", "BatchEmailParams"),
          Map.entry("emails.update", "UpdateEmailParams"),
          Map.entry("events.send", "SendEventParams"),
          Map.entry("segments.create", "CreateSegmentParams"),
          Map.entry("segments.update", "UpdateSegmentParams"),
          Map.entry("segments.contacts.add", "AddSegmentContactsParams"),
          Map.entry("suppressions.create", "CreateSuppressionParams"),
          Map.entry("templates.create", "CreateTemplateParams"),
          Map.entry("templates.update", "UpdateTemplateParams"),
          Map.entry("topics.create", "CreateTopicParams"),
          Map.entry("topics.update", "UpdateTopicParams"),
          Map.entry("webhooks.create", "CreateWebhookParams"),
          Map.entry("webhooks.update", "UpdateWebhookParams"),
          Map.entry("webhooks.test", "TestWebhookParams"));

  /** The params class for each operation with query parameters. */
  static final Map<String, String> QUERIES =
      Map.of(
          "emails.list", "ListParams",
          "receivedEmails.list", "ListReceivedEmailsParams",
          "contacts.list", "ListContactsParams",
          "broadcasts.list", "ListParams",
          "suppressions.list", "ListSuppressionsParams",
          "webhooks.deliveries.list", "ListParams");

  /**
   * Request properties the API refuses in a batch although the batch items share the single-send
   * schema ("No attachments or scheduling."): BatchEmailParams has no setter for them.
   */
  static final List<String> NOT_IN_BATCH = List.of("attachments", "scheduled_at");

  static JsonNode body(JsonNode operation) {
    JsonNode schema =
        Spec.resolve(
            operation.path("requestBody").path("content").path("application/json").path("schema"));
    return schema.path("type").asText().equals("array")
        ? Spec.resolve(schema.path("items"))
        : schema;
  }

  @Test
  void everyRequestPropertyAndQueryParameterHasASetter() throws Exception {
    List<String> missing = new ArrayList<>();
    TreeSet<String> bodies = new TreeSet<>();
    for (Map.Entry<String, JsonNode> operation : Spec.operations()) {
      JsonNode op = operation.getValue();
      if (op.has("requestBody")) {
        bodies.add(operation.getKey());
        String params = BODIES.get(operation.getKey());
        if (params == null) {
          missing.add(operation.getKey() + ": no params class");
          continue;
        }
        Class<?> setters = setterClass(params);
        boolean batch = operation.getKey().equals("emails.batch");
        if (batch) {
          assertThat(op.path("description").asText()).contains("No attachments or scheduling.");
        }
        body(op)
            .path("properties")
            .fieldNames()
            .forEachRemaining(property -> {
              boolean refused = batch && NOT_IN_BATCH.contains(property);
              if (hasSetter(setters, Spec.camel(property)) == refused) {
                missing.add(params + "." + Spec.camel(property) + (refused ? " (refused)" : ""));
              }
            });
      }
      for (JsonNode parameter : op.path("parameters")) {
        if (!parameter.path("in").asText().equals("query")) {
          continue;
        }
        String params = QUERIES.get(operation.getKey());
        String name = Spec.camel(parameter.path("name").asText());
        if (params == null || !hasSetter(setterClass(params), name)) {
          missing.add(operation.getKey() + " ?" + name);
        }
      }
    }
    assertThat(missing).isEmpty();
    assertThat(bodies).isEqualTo(new TreeSet<>(BODIES.keySet()));
  }

  /**
   * The typed values a request body takes (an enum, or an object such as a template variable):
   * every nested property and every enum value of the spec reaches the wire. A request enum without
   * a constant reads as {@code UNKNOWN} and is written back as {@code "unknown"}; a nested property
   * the type lacks is dropped.
   */
  @Test
  void everyNestedRequestPropertyAndEnumValueIsSent() throws Exception {
    List<String> missing = new ArrayList<>();
    int checked = 0;
    for (Map.Entry<String, JsonNode> operation : Spec.operations()) {
      String params = BODIES.get(operation.getKey());
      if (params == null) {
        continue;
      }
      Class<?> setters = setterClass(params);
      for (Map.Entry<String, JsonNode> property :
          body(operation.getValue()).path("properties").properties()) {
        JsonNode schema = Spec.resolve(property.getValue());
        JsonNode item = Spec.type(schema).equals("array") ? schema.path("items") : schema;
        for (Class<?> type : valueTypes(setters, Spec.camel(property.getKey()))) {
          String label = params + "." + Spec.camel(property.getKey()) + " (" + type.getSimpleName();
          if (type.isEnum()) {
            checked++;
            for (JsonNode value : Spec.resolve(item).path("enum")) {
              Object constant = Json.mapper().convertValue(value, type);
              if (!value.equals(Json.mapper().valueToTree(constant))) {
                missing.add(label + "): " + value);
              }
            }
          } else if (Spec.resolve(item).has("properties")) {
            checked++;
            missing.addAll(nestedGaps(label, type, item));
          }
        }
      }
    }
    assertThat(checked).isGreaterThan(10);
    assertThat(missing).isEmpty();
  }

  /** The value types a builder's setters of this name take: list elements, varargs, values. */
  private static List<Class<?>> valueTypes(Class<?> builder, String name) {
    List<Class<?>> types = new ArrayList<>();
    for (Method method : builder.getMethods()) {
      if (!method.getName().equals(name) || method.getParameterCount() != 1) {
        continue;
      }
      java.lang.reflect.Type parameter = method.getGenericParameterTypes()[0];
      Class<?> type = method.getParameterTypes()[0];
      if (parameter instanceof java.lang.reflect.ParameterizedType
          && List.class.isAssignableFrom(type)) {
        java.lang.reflect.Type element =
            ((java.lang.reflect.ParameterizedType) parameter).getActualTypeArguments()[0];
        type = element instanceof Class ? (Class<?>) element : Object.class;
      } else if (type.isArray()) {
        type = type.getComponentType();
      }
      if ((type.isEnum() || type.getName().startsWith("dev.isent.")) && !types.contains(type)) {
        types.add(type);
      }
    }
    return types;
  }

  /**
   * What an object a request takes is missing. A type Jackson can read (it has a creator) is read
   * from a sample with every property, once per enum value, and must write the same JSON back; any
   * other (built by factories, such as attachments) needs an accessor per property.
   */
  private static List<String> nestedGaps(String label, Class<?> type, JsonNode schema)
      throws Exception {
    List<String> gaps = new ArrayList<>();
    boolean readable =
        Stream.concat(
                Arrays.stream(type.getDeclaredConstructors()),
                Arrays.stream(type.getDeclaredMethods()))
            .anyMatch(m ->
                ((java.lang.reflect.AnnotatedElement) m)
                    .isAnnotationPresent(com.fasterxml.jackson.annotation.JsonCreator.class));
    if (!readable) {
      Spec.resolve(schema)
          .path("properties")
          .fieldNames()
          .forEachRemaining(property -> {
            if (!hasSetter(type, Spec.camel(property))) {
              gaps.add(label + ")." + Spec.camel(property));
            }
          });
      return gaps;
    }
    int variants = 1;
    for (JsonNode values : enumsOf(schema, new ArrayList<>())) {
      variants = Math.max(variants, values.size());
    }
    for (int i = 0; i < variants; i++) {
      JsonNode sample = Spec.sample(schema, i);
      JsonNode back = Json.mapper().valueToTree(Json.mapper().treeToValue(sample, type));
      if (!Spec.sameJson(back, sample)) {
        gaps.add(label + "): " + back + " from " + sample);
      }
    }
    return gaps;
  }

  private static Class<?> setterClass(String params) throws ClassNotFoundException {
    Class<?> type = Class.forName("dev.isent.models." + params);
    return Arrays.stream(type.getClasses())
        .filter(c -> c.getSimpleName().equals("Builder"))
        .findFirst()
        .orElse(type);
  }

  private static boolean hasSetter(Class<?> type, String name) {
    // A value type made by a factory (TopicSubscription.of) has no setters: its accessor proves the
    // field.
    int parameters = type.getSimpleName().equals("Builder") ? 1 : 0;
    return Arrays.stream(type.getMethods())
        .anyMatch(m -> m.getName().equals(name) && m.getParameterCount() >= parameters);
  }

  @Test
  void everyApiErrorNameIsKnown() {
    List<String> spec = new ArrayList<>();
    Spec.schemas()
        .path("ApiError")
        .path("properties")
        .path("name")
        .path("enum")
        .forEach(n -> spec.add(n.asText()));
    assertThat(spec).isNotEmpty();
    List<String> known =
        Arrays.stream(ErrorName.values()).map(ErrorName::value).collect(Collectors.toList());
    assertThat(known).containsAll(spec);
    spec.forEach(
        name -> assertThat(ErrorName.fromValue(name)).isNotEqualTo(ErrorName.UNRECOGNIZED));
  }

  @Test
  void paginatedOperationsAutoPaginate() throws Exception {
    List<String> paginated = new ArrayList<>();
    for (Map.Entry<String, JsonNode> operation : Spec.operations()) {
      if (operation.getValue().has("x-isent-pagination")) {
        paginated.add(operation.getKey());
      }
    }
    assertThat(paginated).containsExactlyInAnyOrderElementsOf(QUERIES.keySet());
    for (String op : paginated) {
      String[] path = op.replaceAll("\\.list$", ".iterate").split("\\.");
      assertThat(resolves(IsentClient.class, path)).as(op).isTrue();
      assertThat(resolves(IsentAsyncClient.class, path)).as(op).isTrue();
    }
  }
}
