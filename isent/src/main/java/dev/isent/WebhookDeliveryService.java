package dev.isent;

import dev.isent.models.ListParams;
import dev.isent.models.Page;
import dev.isent.models.WebhookDelivery;

/** The deliveries of a webhook endpoint. Get it from {@link IsentClient}. */
public final class WebhookDeliveryService {
  private final WebhookDeliveryServiceAsync async;

  WebhookDeliveryService(WebhookDeliveryServiceAsync async) {
    this.async = async;
  }

  /**
   * One page of an endpoint's deliveries, newest first. {@code GET /webhooks/{id}/deliveries}.
   *
   * @param webhookId the endpoint's id
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<WebhookDelivery> list(String webhookId) {
    return list(webhookId, null, null);
  }

  /**
   * One page of an endpoint's deliveries, newest first. {@code GET /webhooks/{id}/deliveries}.
   *
   * @param webhookId the endpoint's id
   * @param params the page size and cursor, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<WebhookDelivery> list(String webhookId, ListParams params) {
    return list(webhookId, params, null);
  }

  /**
   * One page of an endpoint's deliveries, newest first. {@code GET /webhooks/{id}/deliveries}.
   *
   * @param webhookId the endpoint's id
   * @param params the page size and cursor, or null
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<WebhookDelivery> list(String webhookId, ListParams params, RequestOptions options) {
    return HttpCore.await(async.list(webhookId, params, options));
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @param webhookId the endpoint's id
   * @return the items
   */
  public AutoPager<WebhookDelivery> iterate(String webhookId) {
    return iterate(webhookId, null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param webhookId the endpoint
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AutoPager<WebhookDelivery> iterate(String webhookId, ListParams params) {
    return iterate(webhookId, params, null);
  }

  /**
   * Every matching item from {@code params.after()} on, fetched page by page as you go; the other
   * parameters (filters, page size) are kept on every page.
   *
   * @param webhookId the endpoint's id
   * @param params filters, page size and where to start, or null
   * @param options per-call options for every page, or null
   * @return the items
   */
  public AutoPager<WebhookDelivery> iterate(
      String webhookId, ListParams params, RequestOptions options) {
    ListParams start = params == null ? ListParams.builder().build() : params;
    return new AutoPager<>(
        after -> list(webhookId, start.toBuilder().after(after).build(), options),
        WebhookDelivery::id,
        start.after().orElse(null));
  }

  /**
   * Sends the same event again (same webhook-id) as a new delivery, tried once right away. {@code
   * POST /webhooks/{id}/deliveries/{deliveryId}/replay}.
   *
   * @param webhookId the endpoint's id
   * @param deliveryId the delivery's id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookDelivery replay(String webhookId, String deliveryId) {
    return replay(webhookId, deliveryId, null);
  }

  /**
   * Sends the same event again (same webhook-id) as a new delivery, tried once right away. {@code
   * POST /webhooks/{id}/deliveries/{deliveryId}/replay}.
   *
   * @param webhookId the endpoint's id
   * @param deliveryId the delivery's id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookDelivery replay(String webhookId, String deliveryId, RequestOptions options) {
    return HttpCore.await(async.replay(webhookId, deliveryId, options));
  }
}
