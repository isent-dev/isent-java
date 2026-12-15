package dev.isent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.isent.internal.Json;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The shared spec and contract files, read from the repository (never copied). */
final class Spec {
  private static final JsonNodeFactory NODES = JsonNodeFactory.instance;
  static final JsonNode SPEC = read("openapi/isent.openapi.json");

  private Spec() {}

  static Path repo(String relative) {
    String root = System.getProperty("isent.repoRoot", "..");
    return Paths.get(root).resolve(relative);
  }

  static JsonNode read(String relative) {
    try {
      return Json.mapper().readTree(Files.readAllBytes(repo(relative)));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static JsonNode schemas() {
    return SPEC.path("components").path("schemas");
  }

  /** Every operation: operationId to the operation node. */
  static List<Map.Entry<String, JsonNode>> operations() {
    List<Map.Entry<String, JsonNode>> out = new ArrayList<>();
    SPEC.path("paths")
        .properties()
        .forEach(path ->
            path.getValue()
                .properties()
                .forEach(op -> {
                  if (op.getValue().has("operationId")) {
                    out.add(Map.entry(op.getValue().get("operationId").asText(), op.getValue()));
                  }
                }));
    return out;
  }

  static JsonNode resolve(JsonNode schema) {
    JsonNode current = schema;
    while (current.has("$ref")) {
      String ref = current.get("$ref").asText();
      current = schemas().path(ref.substring(ref.lastIndexOf('/') + 1));
    }
    return current;
  }

  static boolean nullable(JsonNode schema) {
    JsonNode s = resolve(schema);
    if (s.path("type").isArray()) {
      for (JsonNode type : s.get("type")) {
        if (type.asText().equals("null")) {
          return true;
        }
      }
    }
    for (String key : new String[] {"anyOf", "oneOf"}) {
      for (JsonNode option : s.path(key)) {
        if (option.path("type").asText().equals("null")) {
          return true;
        }
      }
    }
    return false;
  }

  static String type(JsonNode schema) {
    JsonNode s = resolve(schema);
    if (s.has("const")) {
      return "const";
    }
    JsonNode type = s.path("type");
    if (type.isArray()) {
      for (JsonNode t : type) {
        if (!t.asText().equals("null")) {
          return t.asText();
        }
      }
    }
    if (type.isTextual()) {
      return type.asText();
    }
    if (s.has("properties")) {
      return "object";
    }
    for (String key : new String[] {"anyOf", "oneOf"}) {
      for (JsonNode option : s.path(key)) {
        if (!option.path("type").asText().equals("null")) {
          return type(option);
        }
      }
    }
    return "any";
  }

  /**
   * A sample value with every property filled (never null), enums at {@code enumIndex} (clamped).
   */
  static JsonNode sample(JsonNode schema, int enumIndex) {
    JsonNode s = resolve(schema);
    if (s.has("const")) {
      return s.get("const");
    }
    if (s.has("enum")) {
      JsonNode values = s.get("enum");
      return values.get(Math.min(enumIndex, values.size() - 1));
    }
    for (String key : new String[] {"anyOf", "oneOf"}) {
      if (s.has(key) && !s.has("type")) {
        JsonNode chosen = null;
        for (JsonNode option : s.get(key)) {
          boolean integerAsString = option.path("format").asText().equals("integer");
          if (!option.path("type").asText().equals("null") && !integerAsString && chosen == null) {
            chosen = option;
          }
        }
        if (chosen != null) {
          return sample(chosen, enumIndex);
        }
      }
    }
    switch (type(s)) {
      case "object":
        ObjectNode object = NODES.objectNode();
        java.util.Set<Map.Entry<String, JsonNode>> properties = s.path("properties").properties();
        if (properties.isEmpty()) {
          if (s.path("additionalProperties").isObject()) {
            object.set("Custom-Key", sample(s.path("additionalProperties"), enumIndex));
            return object;
          }
          object.put("plan_tier", "pro");
          object.put("Custom-Key", 1);
          return object;
        }
        properties.forEach(p -> object.set(p.getKey(), sample(p.getValue(), enumIndex)));
        return object;
      case "array":
        ArrayNode array = NODES.arrayNode();
        array.add(sample(s.path("items"), enumIndex));
        return array;
      case "string":
        return NODES.textNode(
            "date-time".equals(s.path("format").asText()) ? "2026-12-03T10:00:00Z" : "text");
      case "integer":
        return NODES.numberNode(7);
      case "number":
        return NODES.numberNode(1.5);
      case "boolean":
        return NODES.booleanNode(true);
      default:
        return NODES.textNode("any");
    }
  }

  /** Equal JSON, numbers compared by value (7 as an int equals 7 as a long). */
  static boolean sameJson(JsonNode a, JsonNode b) {
    return a.equals(
        (x, y) -> {
          if (x.isNumber() && y.isNumber()) {
            return x.decimalValue().compareTo(y.decimalValue());
          }
          return x.equals(y) ? 0 : 1;
        },
        b);
  }

  static String camel(String snake) {
    StringBuilder out = new StringBuilder();
    boolean upper = false;
    for (int i = 0; i < snake.length(); i++) {
      char c = snake.charAt(i);
      if (c == '_' || c == '-') {
        upper = true;
      } else {
        out.append(upper ? Character.toUpperCase(c) : c);
        upper = false;
      }
    }
    return out.toString();
  }
}
