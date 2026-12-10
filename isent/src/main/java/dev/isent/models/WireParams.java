package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Base of the request parameters: exactly the fields the caller set, in the order set, as they go
 * on the wire. A field never set is left out; a nullable field set to {@code null} is sent as
 * {@code null} (it clears the value); an empty list or map is sent empty.
 */
abstract class WireParams {
  private final Map<String, Object> fields;

  WireParams(Map<String, Object> fields) {
    this.fields = Collections.unmodifiableMap(new LinkedHashMap<>(fields));
  }

  @JsonValue
  final Map<String, Object> wire() {
    return fields;
  }

  final Map<String, Object> copyFields() {
    return new LinkedHashMap<>(fields);
  }

  final Object field(String name) {
    return fields.get(name);
  }

  @Override
  public final boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    return o != null && getClass() == o.getClass() && fields.equals(((WireParams) o).fields);
  }

  @Override
  public final int hashCode() {
    return Objects.hash(getClass(), fields);
  }

  @Override
  public String toString() {
    return getClass().getSimpleName() + fields;
  }

  /** Shared setters of the parameter builders. */
  abstract static class Builder<B extends Builder<B>> {
    final Map<String, Object> fields;

    Builder(Map<String, Object> fields) {
      this.fields = fields;
    }

    abstract B self();

    /** Sets a field; null leaves it out. */
    final B set(String name, Object value) {
      if (value == null) {
        fields.remove(name);
      } else {
        fields.put(name, value);
      }
      return self();
    }

    /** Sets a field the API accepts as null: null is sent, to clear the value. */
    final B setNullable(String name, Object value) {
      fields.put(name, value);
      return self();
    }

    /** Sets a list (an empty list is sent empty); null leaves it out. */
    final B setList(String name, Collection<?> values) {
      return set(
          name, values == null ? null : Collections.unmodifiableList(new ArrayList<>(values)));
    }

    /** Sets a map, keeping its keys as given; null leaves it out. */
    final B setMap(String name, Map<String, ?> values) {
      return set(
          name, values == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }

    /** Appends to a list field. */
    final B add(String name, Object value) {
      Objects.requireNonNull(value, name);
      List<Object> list = new ArrayList<>();
      Object current = fields.get(name);
      if (current instanceof Collection) {
        list.addAll((Collection<?>) current);
      }
      list.add(value);
      fields.put(name, Collections.unmodifiableList(list));
      return self();
    }

    /** Puts one entry into a map field. */
    final B put(String name, String key, Object value) {
      Objects.requireNonNull(key, "key");
      Map<String, Object> map = new LinkedHashMap<>();
      Object current = fields.get(name);
      if (current instanceof Map) {
        ((Map<?, ?>) current).forEach((k, v) -> map.put((String) k, v));
      }
      map.put(key, value);
      fields.put(name, Collections.unmodifiableMap(map));
      return self();
    }

    final void require(String... names) {
      for (String name : names) {
        if (fields.get(name) == null) {
          throw new IllegalStateException(name + " is required");
        }
      }
    }
  }
}
