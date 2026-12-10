package dev.isent;

import dev.isent.models.ApiKey;
import dev.isent.models.ApiKeyCreated;
import dev.isent.models.CreateApiKeyParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Keys for the API and SMTP. Every method returns a {@link CompletableFuture}. Get it from {@link
 * IsentAsyncClient}.
 */
public final class ApiKeyServiceAsync {
  private final HttpCore core;

  ApiKeyServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Every API key, without tokens. {@code GET /api-keys}. Only keys that work now: revoked and
   * expired keys are left out.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<ApiKey>> list() {
    return list(null);
  }

  /**
   * Every API key, without tokens. {@code GET /api-keys}. Only keys that work now: revoked and
   * expired keys are left out. The future fails with an {@link IsentException}.
   *
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<ApiKey>> list(RequestOptions options) {
    return core.execute(Call.list("/api-keys", ApiKey.class), options);
  }

  /**
   * Creates an API key. The answer carries the token, shown only here. {@code POST /api-keys}. A
   * key created with an API key is tied to it: revoking that key revokes this one too, and it
   * expires when that key does ({@code expiresAt}). To rotate a key, create the replacement in the
   * dashboard or with a key you keep. A team can hold 50 active keys; past that, this fails with
   * 422 until a key is revoked.
   *
   * @param params the key
   * @return a future of the result
   */
  public CompletableFuture<ApiKeyCreated> create(CreateApiKeyParams params) {
    return create(params, null);
  }

  /**
   * Creates an API key. The answer carries the token, shown only here. {@code POST /api-keys}. A
   * key created with an API key is tied to it: revoking that key revokes this one too, and it
   * expires when that key does ({@code expiresAt}). To rotate a key, create the replacement in the
   * dashboard or with a key you keep. A team can hold 50 active keys; past that, this fails with
   * 422 until a key is revoked. The future fails with an {@link IsentException}.
   *
   * @param params the key
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<ApiKeyCreated> create(
      CreateApiKeyParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/api-keys", ApiKeyCreated.class).body(params), options);
  }

  /**
   * Revokes an API key. {@code DELETE /api-keys/{id}}. Requests with it fail from now on. Keys
   * created with this key (their {@code parentKeyId}) are revoked too, and the keys they created:
   * to rotate a key, create the replacement in the dashboard or with a key you keep.
   *
   * @param id the id
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id) {
    return delete(id, null);
  }

  /**
   * Revokes an API key. {@code DELETE /api-keys/{id}}. Requests with it fail from now on. Keys
   * created with this key (their {@code parentKeyId}) are revoked too, and the keys they created:
   * to rotate a key, create the replacement in the dashboard or with a key you keep. The future
   * fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id, RequestOptions options) {
    return core.execute(Call.delete("/api-keys/" + Call.seg(id), DeletedObject.class), options);
  }
}
