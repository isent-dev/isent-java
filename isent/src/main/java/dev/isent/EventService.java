package dev.isent;

import dev.isent.models.EventAccepted;
import dev.isent.models.SendEventParams;

/** Start automations from your app. Get it from {@link IsentClient}. */
public final class EventService {
  private final EventServiceAsync async;

  EventService(EventServiceAsync async) {
    this.async = async;
  }

  /**
   * Sends an event, which starts the automations listening for it. Idempotent: an Idempotency-Key
   * (UUID v7) is sent for you unless the call sets one. {@code POST /events}.
   *
   * @param params the event
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public EventAccepted send(SendEventParams params) {
    return send(params, null);
  }

  /**
   * Sends an event, which starts the automations listening for it. Idempotent: an Idempotency-Key
   * (UUID v7) is sent for you unless the call sets one. {@code POST /events}.
   *
   * @param params the event
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public EventAccepted send(SendEventParams params, RequestOptions options) {
    return HttpCore.await(async.send(params, options));
  }
}
