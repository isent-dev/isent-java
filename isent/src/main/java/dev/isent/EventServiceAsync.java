package dev.isent;

import dev.isent.models.EventAccepted;
import dev.isent.models.SendEventParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Start automations from your app. Every method returns a {@link CompletableFuture}. Get it from
 * {@link IsentAsyncClient}.
 */
public final class EventServiceAsync {
  private final HttpCore core;

  EventServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Sends an event, which starts the automations listening for it. Idempotent: an Idempotency-Key
   * (UUID v7) is sent for you unless the call sets one. {@code POST /events}.
   *
   * @param params the event
   * @return a future of the result
   */
  public CompletableFuture<EventAccepted> send(SendEventParams params) {
    return send(params, null);
  }

  /**
   * Sends an event, which starts the automations listening for it. Idempotent: an Idempotency-Key
   * (UUID v7) is sent for you unless the call sets one. {@code POST /events}. The future fails with
   * an {@link IsentException}.
   *
   * @param params the event
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<EventAccepted> send(SendEventParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.post("/events", EventAccepted.class).body(params).idempotent(), options);
  }
}
