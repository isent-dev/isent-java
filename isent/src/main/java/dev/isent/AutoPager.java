package dev.isent;

import dev.isent.models.Page;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Every item of a paginated list, fetched page by page as you iterate ({@code after} = the last id
 * while {@code has_more}). Each {@link #iterator()} or {@link #stream()} starts again from the
 * first page. A failed page throws its {@link IsentException} from {@code hasNext()}.
 *
 * <pre>{@code
 * for (Contact contact : client.contacts().iterate()) { ... }
 * client.emails().iterate().stream().limit(500).forEach(...);
 * }</pre>
 *
 * @param <T> the item type
 */
public final class AutoPager<T> implements Iterable<T> {
  private final Function<String, Page<T>> fetch;
  private final Function<T, String> idOf;
  private final String start;

  AutoPager(Function<String, Page<T>> fetch, Function<T, String> idOf, String start) {
    this.fetch = fetch;
    this.idOf = idOf;
    this.start = start;
  }

  @Override
  public Iterator<T> iterator() {
    return new Iterator<T>() {
      private Iterator<T> items = Collections.emptyIterator();
      private String cursor = start;
      private boolean done;

      @Override
      public boolean hasNext() {
        while (!items.hasNext()) {
          if (done) {
            return false;
          }
          Page<T> page = fetch.apply(cursor);
          List<T> data = page.data();
          items = data.iterator();
          T last = data.isEmpty() ? null : data.get(data.size() - 1);
          String next = last == null ? null : idOf.apply(last);
          if (!page.hasMore() || next == null) {
            done = true;
          } else {
            cursor = next;
          }
        }
        return true;
      }

      @Override
      public T next() {
        if (!hasNext()) {
          throw new NoSuchElementException();
        }
        return items.next();
      }
    };
  }

  /**
   * The items as a sequential stream that fetches pages lazily.
   *
   * @return the stream
   */
  public Stream<T> stream() {
    return StreamSupport.stream(spliterator(), false);
  }
}
