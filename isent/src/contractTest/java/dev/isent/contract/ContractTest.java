package dev.isent.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import dev.isent.Attachment;
import dev.isent.IsentClient;
import dev.isent.IsentException;
import dev.isent.IsentObject;
import dev.isent.RequestOptions;
import dev.isent.models.EmailTag;
import dev.isent.models.TemplateRef;
import dev.isent.models.TemplateVariable;
import dev.isent.models.TemplateVariableType;
import dev.isent.models.TopicSubscription;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Runs every scenario of tests/contract/scenarios.json through the public API against a Prism mock
 * of the spec (ISENT_CONTRACT_URL): the wire inputs are turned into the SDK's typed params with
 * their builders, and the expectations are checked on what went over the wire.
 */
class ContractTest {
  private static final ObjectMapper JSON = JsonMapper.builder().build();
  private static final Path ROOT = Paths.get(System.getProperty("isent.repoRoot", "../.."));
  private static final JsonNode SPEC = read("openapi/isent.openapi.json");
  private static final String URL = System.getenv("ISENT_CONTRACT_URL");

  private static JsonNode read(String relative) {
    try {
      return JSON.readTree(Files.readAllBytes(ROOT.resolve(relative)));
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  static Stream<Arguments> scenarios() {
    List<Arguments> out = new ArrayList<>();
    read("tests/contract/scenarios.json")
        .get("scenarios")
        .forEach(s -> out.add(Arguments.of(s.get("name").asText(), s)));
    return out.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("scenarios")
  void scenario(String name, JsonNode scenario) throws Exception {
    assertThat(URL).as("ISENT_CONTRACT_URL (the Prism mock)").isNotBlank();
    JsonNode options = scenario.path("options");
    JsonNode expect = scenario.path("expect");
    RecordingHttpClient http = new RecordingHttpClient(HttpClient.newHttpClient());
    IsentClient client =
        IsentClient.builder()
            .apiKey("is_test_contract")
            .baseUrl(URL)
            .maxRetries(options.path("max_retries").asInt(0))
            .httpClient(http)
            .build();
    RequestOptions.Builder call = RequestOptions.builder();
    options
        .path("headers")
        .properties()
        .forEach(h -> call.header(h.getKey(), h.getValue().asText()));
    if (options.has("idempotency_key")) {
      call.idempotencyKey(options.get("idempotency_key").asText());
    }

    String operation = scenario.get("operation").asText();
    if (expect.path("rejected").asBoolean(false)) {
      // The SDK refuses the call with its own argument error and sends nothing.
      assertThatThrownBy(() -> invoke(client, http, operation, scenario, call.build()))
          .isInstanceOf(IllegalArgumentException.class);
      assertThat(http.exchanges).as("requests sent").isEmpty();
      return;
    }
    Object result = null;
    IsentException error = null;
    try {
      result = invoke(client, http, operation, scenario, call.build());
    } catch (IsentException e) {
      error = e;
    }
    List<RecordingHttpClient.Exchange> exchanges = http.exchanges;
    assertThat(exchanges).as("requests sent").hasSize(expect.path("attempts").asInt(1));
    RecordingHttpClient.Exchange last = exchanges.get(exchanges.size() - 1);
    if (expect.has("status")) {
      assertThat(last.status).as("status").isEqualTo(expect.get("status").asInt());
    }

    // Retries reuse the Idempotency-Key.
    assertThat(
            exchanges.stream()
                .map(e -> e.request.headers().firstValue("idempotency-key"))
                .distinct())
        .hasSize(1);

    if (expect.has("error")) {
      assertThat(error).as("an IsentException").isNotNull();
      String expected = expect.get("error").path("name").asText();
      if (expected.equals("$api_error")) {
        List<String> names = new ArrayList<>();
        SPEC.at("/components/schemas/ApiError/properties/name/enum")
            .forEach(n -> names.add(n.asText()));
        assertThat(names).contains(error.name());
      } else {
        assertThat(error.name()).isEqualTo(expected);
      }
      if (expect.get("error").has("status_code")) {
        assertThat(error.statusCode()).hasValue(expect.get("error").get("status_code").asInt());
      }
    } else if (error != null) {
      throw error;
    }

    expect
        .path("request_headers")
        .properties()
        .forEach(h -> {
          List<String> values = last.request.headers().allValues(h.getKey());
          String want = h.getValue().asText();
          if (want.equals("$present")) {
            assertThat(values).as(h.getKey()).hasSize(1);
            assertThat(values.get(0)).isNotBlank();
          } else if (want.equals("$absent")) {
            assertThat(values).as(h.getKey()).isEmpty();
          } else {
            assertThat(values).as(h.getKey()).containsExactly(want);
          }
        });
    if (expect.has("request_body")) {
      assertThat(JSON.readTree(last.body)).as("request body").isEqualTo(expect.get("request_body"));
    }
    if (expect.has("response_headers")) {
      // On a result its ResponseInfo, on an error the exception's headers.
      IsentException failure = error;
      java.util.function.Function<String, java.util.Optional<String>> header =
          failure != null
              ? failure::header
              : ((IsentObject) result)
                  .responseInfo()
                  .map(i ->
                      (java.util.function.Function<String, java.util.Optional<String>>) i::header)
                  .orElseThrow();
      expect
          .get("response_headers")
          .properties()
          .forEach(h -> {
            String want = h.getValue().asText();
            if (want.equals("$present")) {
              assertThat(header.apply(h.getKey())).as(h.getKey()).isPresent();
            } else {
              assertThat(header.apply(h.getKey())).as(h.getKey()).hasValue(want);
            }
          });
    }
    if (expect.has("data_keys")) {
      JsonNode data = dev.isent.internal.Json.mapper().valueToTree(result);
      expect
          .get("data_keys")
          .forEach(k -> assertThat(data.has(k.asText())).as("data key " + k).isTrue());
    }
    if (scenario.has("paginate")) {
      for (int i = 1; i < exchanges.size(); i++) {
        URI previous = exchanges.get(i - 1).request.uri();
        URI next = exchanges.get(i).request.uri();
        assertThat(query(next)).containsEntry("after", lastIdOn(previous));
        Map<String, String> kept = query(previous);
        kept.remove("after");
        assertThat(query(next)).containsAllEntriesOf(kept);
      }
    }
  }

  private String lastIdOn(URI page) throws Exception {
    // Prism's answers are static: the page just fetched again has the same items.
    HttpClient plain = HttpClient.newHttpClient();
    java.net.http.HttpResponse<String> response =
        plain.send(
            java.net.http.HttpRequest.newBuilder(page)
                .header("authorization", "Bearer is_test_contract")
                .build(),
            java.net.http.HttpResponse.BodyHandlers.ofString());
    JsonNode data = JSON.readTree(response.body()).get("data");
    return data.get(data.size() - 1).get("id").asText();
  }

  private static Map<String, String> query(URI uri) {
    Map<String, String> out = new LinkedHashMap<>();
    if (uri.getRawQuery() != null) {
      for (String pair : uri.getRawQuery().split("&", -1)) {
        int eq = pair.indexOf('=');
        out.put(pair.substring(0, eq), pair.substring(eq + 1));
      }
    }
    return out;
  }

  // ---- calling the SDK ----

  /** The operation's path parameters, in path order. */
  private static List<String> pathParams(String operation, JsonNode scenario) {
    List<String> out = new ArrayList<>();
    SPEC.get("paths")
        .properties()
        .forEach(path ->
            path.getValue()
                .properties()
                .forEach(op -> {
                  if (op.getValue().path("operationId").asText().equals(operation)) {
                    java.util.regex.Matcher m =
                        java.util.regex.Pattern.compile("\\{(\\w+)\\}").matcher(path.getKey());
                    while (m.find()) {
                      out.add(scenario.path("path").path(m.group(1)).asText());
                    }
                  }
                }));
    return out;
  }

  private static Object invoke(
      IsentClient client,
      RecordingHttpClient http,
      String operation,
      JsonNode scenario,
      RequestOptions options)
      throws Exception {
    List<String> parts = new ArrayList<>(java.util.Arrays.asList(operation.split("\\.", -1)));
    Object target = client;
    for (int i = 0; i < parts.size() - 1; i++) {
      target = target.getClass().getMethod(parts.get(i)).invoke(target);
    }
    List<String> ids = pathParams(operation, scenario);
    boolean paginate = scenario.has("paginate");
    String action = paginate ? "iterate" : parts.get(parts.size() - 1);
    JsonNode input = scenario.has("body") ? scenario.get("body") : scenario.get("query");
    for (Method method : target.getClass().getMethods()) {
      Class<?>[] types = method.getParameterTypes();
      int extra = input == null ? 0 : 1;
      if (!method.getName().equals(action)
          || types.length != ids.size() + extra + 1
          || types[types.length - 1] != RequestOptions.class) {
        continue;
      }
      Object[] args = new Object[types.length];
      for (int i = 0; i < ids.size(); i++) {
        args[i] = ids.get(i);
      }
      if (input != null) {
        args[ids.size()] = convert(input, method.getGenericParameterTypes()[ids.size()]);
      }
      args[types.length - 1] = options;
      Object result;
      try {
        result = method.invoke(target, args);
      } catch (InvocationTargetException e) {
        throw (Exception) e.getCause();
      }
      if (paginate) {
        int pages = scenario.get("paginate").get("pages").asInt();
        Iterator<?> it = ((Iterable<?>) result).iterator();
        while (it.hasNext()) {
          it.next();
          if (http.exchanges.size() >= pages) {
            break;
          }
        }
        return null;
      }
      return result;
    }
    throw new AssertionError("no method for " + operation + " taking " + ids.size() + " ids");
  }

  /**
   * A wire value as the SDK type the setter takes, built with the SDK's own builders and factories.
   */
  private static Object convert(JsonNode value, Type type) throws Exception {
    Class<?> raw = raw(type);
    if (value.isNull()) {
      return null;
    }
    if (Collection.class.isAssignableFrom(raw) && value.isArray()) {
      Type item = ((ParameterizedType) type).getActualTypeArguments()[0];
      List<Object> out = new ArrayList<>();
      for (JsonNode element : value) {
        out.add(convert(element, item));
      }
      return out;
    }
    if (raw == EmailTag.class) {
      return EmailTag.of(value.get("name").asText(), value.get("value").asText());
    }
    if (raw == TopicSubscription.class) {
      return TopicSubscription.of(value.get("id").asText(), value.get("subscribed").asBoolean());
    }
    if (raw == TemplateVariable.class) {
      TemplateVariable variable =
          TemplateVariable.of(
              value.get("key").asText(),
              TemplateVariableType.fromValue(value.get("type").asText()),
              value.has("fallback") ? value.get("fallback").asText() : null);
      return value.has("required")
          ? variable.withRequired(value.get("required").asBoolean())
          : variable;
    }
    if (raw == TemplateRef.class) {
      return value.has("variables")
          ? TemplateRef.of(
              value.get("id").asText(),
              JSON.<Map<String, Object>>convertValue(
                  value.get("variables"),
                  JSON.getTypeFactory().constructMapType(Map.class, String.class, Object.class)))
          : TemplateRef.of(value.get("id").asText());
    }
    if (raw == Attachment.class) {
      Attachment attachment =
          Attachment.fromBase64(value.get("filename").asText(), value.get("content").asText());
      return value.has("content_type")
          ? attachment.withContentType(value.get("content_type").asText())
          : attachment;
    }
    if (raw.isEnum()) {
      return raw.getMethod("fromValue", String.class).invoke(null, value.asText());
    }
    if (raw.getName().startsWith("dev.isent.models.") && value.isObject()) {
      return build(raw, value);
    }
    // The SDK's own mapper, so any type it exposes converts as the SDK would read it.
    ObjectMapper sdk = dev.isent.internal.Json.mapper();
    return sdk.convertValue(value, sdk.getTypeFactory().constructType(type));
  }

  private static Object build(Class<?> params, JsonNode fields) throws Exception {
    Object builder = params.getMethod("builder").invoke(null);
    for (Map.Entry<String, JsonNode> field : fields.properties()) {
      Method setter = setter(builder.getClass(), camel(field.getKey()), field.getValue());
      setter.invoke(builder, convert(field.getValue(), setter.getGenericParameterTypes()[0]));
    }
    return builder.getClass().getMethod("build").invoke(builder);
  }

  /**
   * The setter for a wire value, chosen by the value's JSON type and never by reflection order
   * (getMethods() has none): a string goes to the String overload (scheduledAt(String) rather than
   * scheduledAt(Instant)), an array to the Collection one, and so on.
   */
  private static Method setter(Class<?> builder, String name, JsonNode value) {
    Method best = null;
    int bestScore = -1;
    for (Method method : builder.getMethods()) {
      if (!method.getName().equals(name) || method.getParameterCount() != 1) {
        continue;
      }
      int score = fit(method.getParameterTypes()[0], value);
      if (score > bestScore
          || (score == bestScore && method.toString().compareTo(best.toString()) < 0)) {
        best = method;
        bestScore = score;
      }
    }
    if (best == null || bestScore == 0) {
      throw new AssertionError("no setter " + name + " for " + value + " on " + builder.getName());
    }
    return best;
  }

  /** How well a parameter type takes a JSON value: 0 not at all, 1 by conversion, 2 directly. */
  private static int fit(Class<?> type, JsonNode value) {
    boolean list = Collection.class.isAssignableFrom(type);
    if (value.isArray()) {
      return list ? 2 : 0;
    }
    if (list) {
      return 0;
    }
    if (value.isTextual()) {
      return type == String.class ? 2 : (type.isEnum() ? 1 : 0);
    }
    if (value.isBoolean()) {
      return type == boolean.class || type == Boolean.class ? 2 : 0;
    }
    if (value.isNumber()) {
      return Number.class.isAssignableFrom(type) || (type.isPrimitive() && type != boolean.class)
          ? 2
          : 0;
    }
    if (value.isObject()) {
      return Map.class.isAssignableFrom(type) ? 2 : (type == String.class ? 0 : 1);
    }
    return type.isPrimitive() ? 0 : 1; // null
  }

  private static Class<?> raw(Type type) {
    return type instanceof ParameterizedType
        ? (Class<?>) ((ParameterizedType) type).getRawType()
        : (Class<?>) type;
  }

  private static String camel(String snake) {
    StringBuilder out = new StringBuilder();
    boolean upper = false;
    for (int i = 0; i < snake.length(); i++) {
      char c = snake.charAt(i);
      if (c == '_') {
        upper = true;
      } else {
        out.append(upper ? Character.toUpperCase(c) : c);
        upper = false;
      }
    }
    return out.toString();
  }
}
