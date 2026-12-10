package dev.isent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Every timeout and delay the SDK schedules. A timer is cancelled, and taken off the queue, as soon
 * as the future it guards completes, however it completes, so a resolved attachment or answered
 * call is not held until its deadline. (Up to Java 20, the JDK's orTimeout and completeOnTimeout
 * keep their timer, and the future, after an exceptional completion or a cancel.)
 */
// The futures ignored here are the cancel hooks and the hand-offs off the timer thread.
@SuppressWarnings("FutureReturnValueIgnored")
final class Timers {
  private static final ScheduledThreadPoolExecutor SCHEDULER = scheduler();

  private Timers() {}

  private static ScheduledThreadPoolExecutor scheduler() {
    ScheduledThreadPoolExecutor scheduler =
        new ScheduledThreadPoolExecutor(
            1,
            task -> {
              Thread thread = new Thread(task, "isent-timer");
              thread.setDaemon(true);
              return thread;
            });
    scheduler.setRemoveOnCancelPolicy(true);
    scheduler.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
    return scheduler;
  }

  /**
   * Fails {@code future} with {@code error} unless it completes within {@code millis}.
   *
   * @return {@code future}
   */
  static <F extends CompletableFuture<?>> F expire(
      F future, long millis, Supplier<? extends Throwable> error) {
    if (future.isDone()) {
      return future;
    }
    // The failure runs off the timer thread, as the caller's callbacks run with it.
    ScheduledFuture<?> timer =
        SCHEDULER.schedule(
            () -> {
              CompletableFuture.runAsync(() -> future.completeExceptionally(error.get()));
            },
            millis,
            TimeUnit.MILLISECONDS);
    future.whenComplete((value, failure) -> timer.cancel(false));
    return future;
  }

  /** A future that completes after {@code millis}; cancelling it removes the timer. */
  static CompletableFuture<Void> delay(long millis) {
    CompletableFuture<Void> delay = new CompletableFuture<>();
    ScheduledFuture<?> timer =
        SCHEDULER.schedule(
            () -> {
              CompletableFuture.runAsync(() -> delay.complete(null));
            },
            millis,
            TimeUnit.MILLISECONDS);
    delay.whenComplete((value, failure) -> timer.cancel(false));
    return delay;
  }

  /** Timers still queued; for tests. */
  static int pending() {
    return SCHEDULER.getQueue().size();
  }
}
