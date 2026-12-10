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
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Signed event notifications. Every method returns a {@link CompletableFuture}. Get it from {@link
 * IsentAsyncClient}.
 */
public final class WebhookServiceAsync {
  private final HttpCore core;
  private final WebhookDeliveryServiceAsync deliveries;

  WebhookServiceAsync(HttpCore core) {
    this.core = core;
    this.deliveries = new WebhookDeliveryServiceAsync(core);
  }

  /**
   * The webhookDelivery operations.
   *
   * @return the service
   */
  public WebhookDeliveryServiceAsync deliveries() {
    return deliveries;
  }

  /**
   * Every webhook endpoint. {@code GET /webhooks}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Webhook>> list() {
    return list(null);
  }

  /**
   * Every webhook endpoint. {@code GET /webhooks}. The future fails with an {@link IsentException}.
   *
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Webhook>> list(RequestOptions options) {
    return core.execute(Call.list("/webhooks", Webhook.class), options);
  }

  /**
   * Creates an endpoint. The answer carries the signing secret, shown only here and by {@link
   * #rotateSecret}. {@code POST /webhooks}.
   *
   * @param params the endpoint
   * @return a future of the result
   */
  public CompletableFuture<WebhookWithSecret> create(CreateWebhookParams params) {
    return create(params, null);
  }

  /**
   * Creates an endpoint. The answer carries the signing secret, shown only here and by {@link
   * #rotateSecret}. {@code POST /webhooks}. The future fails with an {@link IsentException}.
   *
   * @param params the endpoint
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<WebhookWithSecret> create(
      CreateWebhookParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/webhooks", WebhookWithSecret.class).body(params), options);
  }

  /**
   * An endpoint (without its secret). {@code GET /webhooks/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Webhook> get(String id) {
    return get(id, null);
  }

  /**
   * An endpoint (without its secret). {@code GET /webhooks/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Webhook> get(String id, RequestOptions options) {
    return core.execute(Call.get("/webhooks/" + Call.seg(id), Webhook.class), options);
  }

  /**
   * Changes an endpoint. {@code PATCH /webhooks/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Webhook> update(String id, UpdateWebhookParams params) {
    return update(id, params, null);
  }

  /**
   * Changes an endpoint. {@code PATCH /webhooks/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Webhook> update(
      String id, UpdateWebhookParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.patch("/webhooks/" + Call.seg(id), Webhook.class).body(params), options);
  }

  /**
   * Deletes an endpoint. {@code DELETE /webhooks/{id}}.
   *
   * @param id the id
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes an endpoint. {@code DELETE /webhooks/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id, RequestOptions options) {
    return core.execute(Call.delete("/webhooks/" + Call.seg(id), DeletedObject.class), options);
  }

  /**
   * Issues a new signing secret; the old one stops working at once. {@code POST
   * /webhooks/{id}/rotate-secret}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<WebhookWithSecret> rotateSecret(String id) {
    return rotateSecret(id, null);
  }

  /**
   * Issues a new signing secret; the old one stops working at once. {@code POST
   * /webhooks/{id}/rotate-secret}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<WebhookWithSecret> rotateSecret(String id, RequestOptions options) {
    return core.execute(
        Call.post("/webhooks/" + Call.seg(id) + "/rotate-secret", WebhookWithSecret.class),
        options);
  }

  /**
   * Sends one signed sample event right away without retries or affecting endpoint failure status.
   * {@code POST /webhooks/{id}/test}.
   *
   * @param id the id
   * @return a future of the delivery
   */
  public CompletableFuture<WebhookDelivery> test(String id) {
    return test(id, null, null);
  }

  /**
   * Sends one signed sample event right away without retries or affecting endpoint failure status.
   * {@code POST /webhooks/{id}/test}.
   *
   * @param id the id
   * @param params which event type to synthesize, or null for the endpoint's first subscribed event
   * @return a future of the delivery
   */
  public CompletableFuture<WebhookDelivery> test(String id, TestWebhookParams params) {
    return test(id, params, null);
  }

  /**
   * Sends one signed sample event right away without retries or affecting endpoint failure status.
   * {@code POST /webhooks/{id}/test}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param params which event type to synthesize, or null for the endpoint's first subscribed event
   * @param options per-call options, or null
   * @return a future of the delivery
   */
  public CompletableFuture<WebhookDelivery> test(
      String id, TestWebhookParams params, RequestOptions options) {
    Call<WebhookDelivery> call =
        Call.post("/webhooks/" + Call.seg(id) + "/test", WebhookDelivery.class);
    if (params != null) {
      call.body(params);
    }
    return core.execute(call, options);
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
