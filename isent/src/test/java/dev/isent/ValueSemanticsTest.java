package dev.isent;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import dev.isent.internal.Json;
import dev.isent.webhooks.WebhookEvent;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every response model and event, from a sample with every property filled: each accessor returns
 * the value (none is lost), equal JSON gives equal models, and changing any single value anywhere
 * makes them unequal.
 */
class ValueSemanticsTest {
  static Stream<Arguments> models() throws Exception {
    List<Arguments> out = new ArrayList<>();
    for (String schema : (Iterable<String>) SpecCoverageTest.responseSchemas()::iterator) {
      if (schema.endsWith("List")) {
        continue;
      }
      JavaType type =
          schema.endsWith("Event") && !schema.equals("EmailEvent")
              ? Json.mapper().getTypeFactory().constructType(WebhookEvent.class)
              : SpecCoverageTest.javaType(schema);
      out.add(Arguments.of(schema, type));
    }
    return out.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("models")
  void accessorsEqualityAndToString(String schema, JavaType type) throws Exception {
    JsonNode sample = Spec.sample(Spec.schemas().get(schema), 0);
    Object a = read(sample, type);
    Object b = read(sample, type);
    assertThat(a).isEqualTo(b).isEqualTo(a).isNotEqualTo(null).isNotEqualTo("other");
    assertThat(a.hashCode()).isEqualTo(b.hashCode());
    assertThat(a.toString()).isNotBlank();
    visit(a, schema, new IdentityHashMap<>());

    List<JsonNode> mutations = new ArrayList<>();
    mutate(sample, sample, mutations);
    for (JsonNode mutated : mutations) {
      Object changed = read(mutated, type);
      assertThat(changed).as("%s changed to%n%s", schema, mutated).isNotEqualTo(a);
      assertThat(a).isNotEqualTo(changed);
    }
  }

  private static Object read(JsonNode json, JavaType type) throws Exception {
    return Json.mapper().readValue(Json.mapper().writeValueAsBytes(json), type);
  }

  /** Calls every accessor, recursively; with every property filled, none is empty. */
  private static void visit(Object value, String where, IdentityHashMap<Object, Boolean> seen)
      throws Exception {
    if (value == null || seen.put(value, true) != null) {
      return;
    }
    if (value instanceof Optional) {
      assertThat((Optional<?>) value).as(where).isPresent();
      visit(((Optional<?>) value).get(), where, seen);
      return;
    }
    if (value instanceof OptionalLong) {
      assertThat((OptionalLong) value).as(where).isPresent();
      return;
    }
    if (value instanceof Collection) {
      assertThat((Collection<?>) value).as(where).isNotEmpty();
      for (Object item : (Collection<?>) value) {
        visit(item, where + "[]", seen);
      }
      return;
    }
    if (value instanceof Map) {
      assertThat((Map<?, ?>) value).as(where).isNotEmpty();
      return;
    }
    Class<?> type = value.getClass();
    if (type.isEnum() || !type.getName().startsWith("dev.isent.")) {
      return;
    }
    for (Method method : type.getMethods()) {
      if (method.getParameterCount() != 0
          || Modifier.isStatic(method.getModifiers())
          || method.getDeclaringClass() == Object.class
          || method.getName().equals("responseInfo")) {
        continue;
      }
      Object result = method.invoke(value);
      assertThat(result).as(where + "." + method.getName()).isNotNull();
      visit(result, where + "." + method.getName(), seen);
    }
  }

  /** Every copy of {@code root} with one value changed. */
  private static void mutate(JsonNode root, JsonNode node, List<JsonNode> out) {
    if (node.isObject()) {
      List<String> names = new ArrayList<>();
      node.fieldNames().forEachRemaining(names::add);
      for (String name : names) {
        JsonNode child = node.get(name);
        if (child.isValueNode()) {
          JsonNode copy = root.deepCopy();
          ((ObjectNode) find(copy, root, node)).set(name, changed(child));
          out.add(copy);
        } else {
          mutate(root, child, out);
          if (child.isArray()) {
            JsonNode copy = root.deepCopy();
            ((ObjectNode) find(copy, root, node)).set(name, Json.mapper().createArrayNode());
            out.add(copy);
          }
        }
      }
    } else if (node.isArray()) {
      for (JsonNode item : node) {
        if (item.isValueNode()) {
          JsonNode copy = root.deepCopy();
          ArrayNode array = (ArrayNode) find(copy, root, node);
          array.set(0, changed(item));
          out.add(copy);
        } else {
          mutate(root, item, out);
        }
      }
    }
  }

  private static JsonNode changed(JsonNode value) {
    if (value.isBoolean()) {
      return BooleanNode.valueOf(!value.asBoolean());
    }
    if (value.isNumber()) {
      return IntNode.valueOf(value.asInt() + 1);
    }
    String text = value.asText();
    if (text.startsWith("2026-")) {
      return TextNode.valueOf(text.replace("2026-", "2027-"));
    }
    return TextNode.valueOf("zz_" + text);
  }

  /** The node in {@code copy} at the same place as {@code target} in {@code original}. */
  @SuppressWarnings("ReferenceEquality") // the very node, not an equal one
  private static JsonNode find(JsonNode copy, JsonNode original, JsonNode target) {
    if (original == target) {
      return copy;
    }
    if (original.isObject()) {
      for (Map.Entry<String, JsonNode> field : original.properties()) {
        JsonNode found = find(copy.get(field.getKey()), field.getValue(), target);
        if (found != null) {
          return found;
        }
      }
    } else if (original.isArray()) {
      for (int i = 0; i < original.size(); i++) {
        JsonNode found = find(copy.get(i), original.get(i), target);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }
}
