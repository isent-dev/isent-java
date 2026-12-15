package dev.isent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.isent.internal.Json;
import dev.isent.models.SandboxEventType;
import dev.isent.models.SimulateEmailParams;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * For every request-body field of every params class: unset is left out, an explicit empty value
 * ({@code ""}, 0, false, [], {}) is sent as given, and null is sent as null where the spec accepts
 * null (else it is left out).
 */
class ParamsWireTest {
  static Stream<Arguments> fields() throws Exception {
    List<Arguments> out = new ArrayList<>();
    for (Map.Entry<String, JsonNode> operation : Spec.operations()) {
      String params = SpecCoverageTest.BODIES.get(operation.getKey());
      if (params == null
          || params.equals("TopicSubscription")
          || operation.getKey().equals("emails.batch")) {
        continue;
      }
      JsonNode body = SpecCoverageTest.body(operation.getValue());
      Class<?> type = Class.forName("dev.isent.models." + params);
      body.path("properties")
          .properties()
          .forEach(property -> {
            for (Method setter : builderClass(type).getMethods()) {
              if (setter.getName().equals(Spec.camel(property.getKey()))
                  && setter.getParameterCount() == 1) {
                out.add(
                    Arguments.of(
                        params
                            + "."
                            + setter.getName()
                            + "("
                            + setter.getParameterTypes()[0].getSimpleName()
                            + ")",
                        type,
                        body,
                        property.getKey(),
                        setter));
              }
            }
          });
    }
    return out.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("fields")
  void unsetEmptyAndNull(String label, Class<?> type, JsonNode body, String property, Method setter)
      throws Exception {
    Map<String, Object> required = requiredFields(type, body, property);
    // The sandbox requires one body. Exercise each setter independently with the other body set.
    if (type == SimulateEmailParams.class) {
      if (!property.equals("event")) {
        required.put("event", SandboxEventType.DELIVERED);
      }
      required.put(property.equals("text") ? "html" : "text", "Hi");
    }
    Class<?> parameter = setter.getParameterTypes()[0];
    Object empty = emptyValue(parameter);

    // unset
    if (body.path("required").toString().contains("\"" + property + "\"")) {
      assertThatThrownBy(() -> build(type, required, null, null))
          .as(label)
          .isInstanceOf(IllegalStateException.class)
          .hasMessageContaining(property);
    } else {
      assertThat(wire(build(type, required, null, null)))
          .as(label + " unset")
          .isEqualTo(expected(required));
    }

    // explicit empty
    if (empty != null) {
      Map<String, Object> withEmpty = new LinkedHashMap<>(required);
      boolean oneOfAList =
          parameter == String.class
              && body.path("properties").path(property).toString().contains("\"array\"");
      // A one-address recipient setter sends a one-element array.
      withEmpty.put(property, oneOfAList ? List.of(empty) : empty);
      JsonNode actual = wire(build(type, required, setter, new Object[] {empty}));
      assertThat(actual).as(label + " explicit empty").isEqualTo(expected(withEmpty));
    }

    // null
    if (!parameter.isPrimitive()) {
      boolean nullable = Spec.nullable(body.path("properties").path(property));
      boolean isRequired = body.path("required").toString().contains("\"" + property + "\"");
      if (nullable) {
        Map<String, Object> withNull = new LinkedHashMap<>(required);
        withNull.put(property, null);
        assertThat(wire(build(type, required, setter, new Object[] {null})))
            .as(label + " null clears")
            .isEqualTo(expected(withNull));
      } else if (!isRequired) {
        assertThat(wire(build(type, required, setter, new Object[] {null})))
            .as(label + " null leaves out")
            .isEqualTo(expected(required));
      }
    }
  }

  private static Map<String, Object> requiredFields(Class<?> type, JsonNode body, String except) {
    Map<String, Object> out = new LinkedHashMap<>();
    for (JsonNode name : body.path("required")) {
      if (name.asText().equals(except)) {
        continue;
      }
      boolean list = body.path("properties").path(name.asText()).toString().contains("\"array\"");
      out.put(name.asText(), list ? List.of("amira@example.com") : "amira@example.com");
    }
    return out;
  }

  private static Object build(
      Class<?> type, Map<String, Object> required, Method setter, Object[] args) throws Exception {
    Object builder = type.getMethod("builder").invoke(null);
    Class<?> builderClass = builderClass(type);
    for (Map.Entry<String, Object> field : required.entrySet()) {
      Class<?> argType =
          field.getValue() instanceof List ? Collection.class : field.getValue().getClass();
      Method method = findSetter(builderClass, Spec.camel(field.getKey()), argType);
      method.invoke(builder, field.getValue());
    }
    if (setter != null) {
      setter.invoke(builder, args);
    }
    try {
      return builderClass.getMethod("build").invoke(builder);
    } catch (InvocationTargetException e) {
      throw (Exception) e.getCause();
    }
  }

  private static Method findSetter(Class<?> builder, String name, Class<?> argType) {
    for (Method method : builder.getMethods()) {
      if (method.getName().equals(name)
          && method.getParameterCount() == 1
          && method.getParameterTypes()[0].isAssignableFrom(argType)) {
        return method;
      }
    }
    for (Method method : builder.getMethods()) {
      if (method.getName().equals(name)
          && method.getParameterCount() == 1
          && method.getParameterTypes()[0].isAssignableFrom(List.class)) {
        return method;
      }
    }
    throw new AssertionError("no setter " + name + " on " + builder);
  }

  private static Class<?> builderClass(Class<?> type) {
    for (Class<?> nested : type.getClasses()) {
      if (nested.getSimpleName().equals("Builder")) {
        return nested;
      }
    }
    throw new AssertionError(type + " has no Builder");
  }

  private static Object emptyValue(Class<?> type) {
    if (type == String.class) {
      return "";
    }
    if (type == Integer.class || type == int.class) {
      return 0;
    }
    if (type == Long.class || type == long.class) {
      return 0L;
    }
    if (type == Boolean.class || type == boolean.class) {
      return false;
    }
    if (Collection.class.isAssignableFrom(type)) {
      return List.of();
    }
    if (Map.class.isAssignableFrom(type)) {
      return Map.of();
    }
    if (type.isEnum()) {
      return type.getEnumConstants()[0];
    }
    if (type == Instant.class) {
      return Instant.EPOCH;
    }
    return null;
  }

  private static JsonNode wire(Object params) {
    return Json.mapper().valueToTree(params);
  }

  private static JsonNode expected(Map<String, Object> fields) {
    ObjectNode node = Json.mapper().createObjectNode();
    fields.forEach((k, v) -> node.set(k, Json.mapper().valueToTree(v)));
    return node;
  }
}
