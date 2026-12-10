package dev.isent;

import dev.isent.models.Page;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Every item of a paginated list, for the asynchronous client: {@link #forEach(Consumer)} fetches
 * page after page ({@code after} = the last id while {@code has_more}) and completes when the list
 * ends. Cancel the returned future to stop early.
 *
 * @param <T> the item type
 */
public final class AsyncAutoPager<T> {
  private final Function<String, CompletableFuture<Page<T>>> fetch;
  private final Function<T, String> idOf;
  private final String start;

  AsyncAutoPager(
      Function<String, CompletableFuture<Page<T>>> fetch, Function<T, String> idOf, String start) {
    this.fetch = fetch;
    this.idOf = idOf;
    this.start = start;
  }

  /**
   * Calls {@code action} with every item, in order.
   *
   * @param action what to do with each item
   * @return a future that completes after the last item, or with the first failure
   */
  public CompletableFuture<Void> forEach(Consumer<? super T> action) {
    Objects.requireNonNull(action, "action");
    Walk walk = new Walk(action);
    walk.from(start);
    return walk.done;
  }

  /** One iteration. Only the page in flight is held, so a long list does not pile up in memory. */
  @SuppressWarnings("FutureReturnValueIgnored")
  private final class Walk {
    private final Consumer<? super T> action;
    private final CompletableFuture<Void> done = new CompletableFuture<>();
    private final AtomicReference<CompletableFuture<Page<T>>> current = new AtomicReference<>();

    Walk(Consumer<? super T> action) {
      this.action = action;
      // One cancellation hook for the whole iteration: it cancels whichever page is in flight.
      done.whenComplete((value, error) -> {
        CompletableFuture<Page<T>> page = current.getAndSet(null);
        if (page != null && done.isCancelled()) {
          page.cancel(true);
        }
      });
    }

    /**
     * Fetches and walks pages from {@code cursor} on. Pages that are already complete are walked in
     * this loop rather than by recursion, so a long list cannot overflow the stack.
     */
    void from(String cursor) {
      String next = cursor;
      while (true) {
        if (done.isDone()) {
          return;
        }
        CompletableFuture<Page<T>> page;
        try {
          page = fetch.apply(next);
        } catch (RuntimeException e) {
          done.completeExceptionally(e);
          return;
        }
        current.set(page);
        if (done.isDone()) {
          // Cancelled between the check above and current.set: the hook may have missed it.
          current.set(null);
          page.cancel(true);
          return;
        }
        if (!page.isDone()) {
          page.whenComplete((result, error) -> {
            String after = walk(page);
            if (after != null) {
              from(after);
            }
          });
          return;
        }
        next = walk(page);
        if (next == null) {
          return;
        }
      }
    }

    /** Gives the page's items to the action; returns the next cursor, or null when finished. */
    private String walk(CompletableFuture<Page<T>> page) {
      current.compareAndSet(page, null);
      try {
        Page<T> result = page.join();
        List<T> data = result.data();
        for (T item : data) {
          if (done.isDone()) {
            return null;
          }
          action.accept(item);
        }
        T last = data.isEmpty() ? null : data.get(data.size() - 1);
        String after = last == null ? null : idOf.apply(last);
        if (!result.hasMore() || after == null) {
          done.complete(null);
          return null;
        }
        return after;
      } catch (RuntimeException e) {
        done.completeExceptionally(HttpCore.unwrap(e));
        return null;
      }
    }
  }
}
