package dev.isent;

import dev.isent.models.CreateWebhookParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.TestWebhookParams;
import dev.isent.models.UpdateWebhookParams;
import dev.isent.models.Webhook;
import dev.isent.models.WebhookDelivery;
import dev.isent.models.WebhookWithSecret;
import dev.isent.webhooks.WebhookEvent;
import dev.isent.webhooks.WebhookVerificationException;
import dev.isent.webhooks.WebhookVerifier;
import java.util.Map;

/** Signed event notifications. Get it from {@link IsentClient}. */
public final class WebhookService {
  private final WebhookServiceAsync async;
  private final WebhookDeliveryService deliveries;

  WebhookService(WebhookServiceAsync async) {
    this.async = async;
    this.deliveries = new WebhookDeliveryService(async.deliveries());
  }

  /**
   * The webhookDelivery operations.
   *
   * @return the service
   */
  public WebhookDeliveryService deliveries() {
    return deliveries;
  }

  /**
   * Every webhook endpoint. {@code GET /webhooks}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Webhook> list() {
    return list(null);
  }

  /**
   * Every webhook endpoint. {@code GET /webhooks}.
   *
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Webhook> list(RequestOptions options) {
    return HttpCore.await(async.list(options));
  }

  /**
   * Creates an endpoint. The answer carries the signing secret, shown only here and by {@link
   * #rotateSecret}. {@code POST /webhooks}.
   *
   * @param params the endpoint
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookWithSecret create(CreateWebhookParams params) {
    return create(params, null);
  }

  /**
   * Creates an endpoint. The answer carries the signing secret, shown only here and by {@link
   * #rotateSecret}. {@code POST /webhooks}.
   *
   * @param params the endpoint
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookWithSecret create(CreateWebhookParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * An endpoint (without its secret). {@code GET /webhooks/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Webhook get(String id) {
    return get(id, null);
  }

  /**
   * An endpoint (without its secret). {@code GET /webhooks/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Webhook get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }

  /**
   * Changes an endpoint. {@code PATCH /webhooks/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Webhook update(String id, UpdateWebhookParams params) {
    return update(id, params, null);
  }

  /**
   * Changes an endpoint. {@code PATCH /webhooks/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Webhook update(String id, UpdateWebhookParams params, RequestOptions options) {
    return HttpCore.await(async.update(id, params, options));
  }

  /**
   * Deletes an endpoint. {@code DELETE /webhooks/{id}}.
   *
   * @param id the id
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes an endpoint. {@code DELETE /webhooks/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id, RequestOptions options) {
    return HttpCore.await(async.delete(id, options));
  }

  /**
   * Issues a new signing secret; the old one stops working at once. {@code POST
   * /webhooks/{id}/rotate-secret}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookWithSecret rotateSecret(String id) {
    return rotateSecret(id, null);
  }

  /**
   * Issues a new signing secret; the old one stops working at once. {@code POST
   * /webhooks/{id}/rotate-secret}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookWithSecret rotateSecret(String id, RequestOptions options) {
    return HttpCore.await(async.rotateSecret(id, options));
  }

  /**
   * Sends one signed sample event right away without retries or affecting endpoint failure status.
   * {@code POST /webhooks/{id}/test}.
   *
   * @param id the id
   * @return the delivery
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookDelivery test(String id) {
    return test(id, null, null);
  }

  /**
   * Sends one signed sample event right away without retries or affecting endpoint failure status.
   * {@code POST /webhooks/{id}/test}.
   *
   * @param id the id
   * @param params which event type to synthesize, or null for the endpoint's first subscribed event
   * @return the delivery
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookDelivery test(String id, TestWebhookParams params) {
    return test(id, params, null);
  }

  /**
   * Sends one signed sample event right away without retries or affecting endpoint failure status.
   * {@code POST /webhooks/{id}/test}.
   *
   * @param id the id
   * @param params which event type to synthesize, or null for the endpoint's first subscribed event
   * @param options per-call options, or null
   * @return the delivery
   * @throws IsentException when the API answers with an error or the request fails
   */
  public WebhookDelivery test(String id, TestWebhookParams params, RequestOptions options) {
    return HttpCore.await(async.test(id, params, options));
  }

  /**
   * Verifies a webhook request and returns its event: the same as {@code new
   * WebhookVerifier(secret).verify(payload, headers)}. Keep a {@link WebhookVerifier} to verify
   * many requests.
   *
   * @param payload the raw body, exactly as received
   * @param headers the request headers, any letter case
   * @param secret the endpoint's signing secret, {@code whsec_...}
   * @return the event
   * @throws WebhookVerificationException when the request does not verify
   */
  public WebhookEvent verify(String payload, Map<String, ?> headers, String secret) {
    return new WebhookVerifier(secret).verify(payload, headers);
  }
}
