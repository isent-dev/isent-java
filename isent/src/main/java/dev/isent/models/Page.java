package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.util.List;
import java.util.Objects;

/**
 * A list the API returns: one page of a paginated list ({@code hasMore()} says whether more
 * follow), or a complete list. To walk every page, use the {@code iterate} methods of the services.
 *
 * @param <T> the item type
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Page<T> extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("has_more")
  private final boolean hasMore;

  @JsonProperty("data")
  private final List<T> data;

  @JsonCreator
  Page(
      @JsonProperty("object") String object,
      @JsonProperty("has_more") Boolean hasMore,
      @JsonProperty("data") List<T> data) {
    this.object = object;
    this.hasMore = hasMore != null && hasMore;
    this.data = Values.list(data);
  }

  /**
   * Always {@code "list"}.
   *
   * @return the object type
   */
  public String object() {
    return object;
  }

  /**
   * Whether more items follow: pass the last id as {@code after} to get them. Always false for
   * complete lists.
   *
   * @return true when there is a next page
   */
  public boolean hasMore() {
    return hasMore;
  }

  /**
   * The items.
   *
   * @return the items, never null
   */
  public List<T> data() {
    return data;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Page<?> that = (Page<?>) o;
    return hasMore == that.hasMore && Objects.equals(object, that.object) && data.equals(that.data);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, hasMore, data);
  }

  @Override
  public String toString() {
    return "Page{hasMore=" + hasMore + ", data=" + data + "}";
  }
}
