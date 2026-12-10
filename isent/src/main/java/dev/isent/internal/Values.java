package dev.isent.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Internal: copies for the immutable models. Not part of the public API. */
public final class Values {
  private Values() {}

  /**
   * An unmodifiable copy, empty for null.
   *
   * @param <T> the item type
   * @param items the items, or null
   * @return the copy
   */
  public static <T> List<T> list(List<T> items) {
    return items == null || items.isEmpty()
        ? Collections.emptyList()
        : Collections.unmodifiableList(new ArrayList<>(items));
  }

  /**
   * An unmodifiable copy that keeps the keys and their order (null values included), empty for
   * null.
   *
   * @param <V> the value type
   * @param map the map, or null
   * @return the copy
   */
  public static <V> Map<String, V> map(Map<String, V> map) {
    return map == null || map.isEmpty()
        ? Collections.emptyMap()
        : Collections.unmodifiableMap(new LinkedHashMap<>(map));
  }
}
