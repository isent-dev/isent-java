package dev.isent;

import dev.isent.models.ApiKey;
import dev.isent.models.ApiKeyCreated;
import dev.isent.models.CreateApiKeyParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;

/** Keys for the API and SMTP. Get it from {@link IsentClient}. */
public final class ApiKeyService {
  private final ApiKeyServiceAsync async;

  ApiKeyService(ApiKeyServiceAsync async) {
    this.async = async;
  }

  /**
   * Every API key, without tokens. {@code GET /api-keys}. Only keys that work now: revoked and
   * expired keys are left out.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ApiKey> list() {
    return list(null);
  }

  /**
   * Every API key, without tokens. {@code GET /api-keys}. Only keys that work now: revoked and
   * expired keys are left out.
   *
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ApiKey> list(RequestOptions options) {
    return HttpCore.await(async.list(options));
  }

  /**
   * Creates an API key. The answer carries the token, shown only here. {@code POST /api-keys}. A
   * key created with an API key is tied to it: revoking that key revokes this one too, and it
   * expires when that key does ({@code expiresAt}). To rotate a key, create the replacement in the
   * dashboard or with a key you keep. A team can hold 50 active keys; past that, this fails with
   * 422 until a key is revoked.
   *
   * @param params the key
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public ApiKeyCreated create(CreateApiKeyParams params) {
    return create(params, null);
  }

  /**
   * Creates an API key. The answer carries the token, shown only here. {@code POST /api-keys}. A
   * key created with an API key is tied to it: revoking that key revokes this one too, and it
   * expires when that key does ({@code expiresAt}). To rotate a key, create the replacement in the
   * dashboard or with a key you keep. A team can hold 50 active keys; past that, this fails with
   * 422 until a key is revoked.
   *
   * @param params the key
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public ApiKeyCreated create(CreateApiKeyParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * Revokes an API key. {@code DELETE /api-keys/{id}}. Requests with it fail from now on. Keys
   * created with this key (their {@code parentKeyId}) are revoked too, and the keys they created:
   * to rotate a key, create the replacement in the dashboard or with a key you keep.
   *
   * @param id the id
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id) {
    return delete(id, null);
  }

  /**
   * Revokes an API key. {@code DELETE /api-keys/{id}}. Requests with it fail from now on. Keys
   * created with this key (their {@code parentKeyId}) are revoked too, and the keys they created:
   * to rotate a key, create the replacement in the dashboard or with a key you keep.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id, RequestOptions options) {
    return HttpCore.await(async.delete(id, options));
  }
}
