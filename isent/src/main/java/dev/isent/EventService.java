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
   * Starts matching automations. A partial 202 sets {@code limitReached}. If all matching runs are
   * blocked the API returns 429 {@code monthly_quota_exceeded}. An Idempotency-Key (UUID v7) is
   * sent for you unless the call sets one. {@code POST /events}.
   *
   * @param params the event
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public EventAccepted send(SendEventParams params) {
    return send(params, null);
  }

  /**
   * Starts matching automations. A partial 202 sets {@code limitReached}. If all matching runs are
   * blocked the API returns 429 {@code monthly_quota_exceeded}. An Idempotency-Key (UUID v7) is
   * sent for you unless the call sets one. {@code POST /events}.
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
