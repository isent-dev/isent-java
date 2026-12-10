package dev.isent;

import dev.isent.models.CreateSuppressionParams;
import dev.isent.models.DeletedSuppression;
import dev.isent.models.ListSuppressionsParams;
import dev.isent.models.Page;
import dev.isent.models.Suppression;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Addresses isent will not send to. Every method returns a {@link CompletableFuture}. Get it from
 * {@link IsentAsyncClient}.
 */
public final class SuppressionServiceAsync {
  private final HttpCore core;

  SuppressionServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * One page of suppressed addresses, newest first. {@code GET /suppressions}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Suppression>> list() {
    return list(null, null);
  }

  /**
   * One page of suppressed addresses, newest first. {@code GET /suppressions}.
   *
   * @param params filters, page size and cursor, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Suppression>> list(ListSuppressionsParams params) {
    return list(params, null);
  }

  /**
   * One page of suppressed addresses, newest first. {@code GET /suppressions}. The future fails
   * with an {@link IsentException}.
   *
   * @param params filters, page size and cursor, or null
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Suppression>> list(
      ListSuppressionsParams params, RequestOptions options) {
    return core.execute(Call.list("/suppressions", Suppression.class).query(params), options);
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AsyncAutoPager<Suppression> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AsyncAutoPager<Suppression> iterate(ListSuppressionsParams params) {
    return iterate(params, null);
  }

  /**
   * Every matching item from {@code params.after()} on, fetched page by page as you go; the other
   * parameters (filters, page size) are kept on every page.
   *
   * @param params filters, page size and where to start, or null
   * @param options per-call options for every page, or null
   * @return the items
   */
  public AsyncAutoPager<Suppression> iterate(
      ListSuppressionsParams params, RequestOptions options) {
    ListSuppressionsParams start =
        params == null ? ListSuppressionsParams.builder().build() : params;
    return new AsyncAutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Suppression::id,
        start.after().orElse(null));
  }

  /**
   * Suppresses an address: status 201 when new, 200 with the existing entry when it was already
   * listed (see {@code responseInfo()}). {@code POST /suppressions}.
   *
   * @param params the address
   * @return a future of the result
   */
  public CompletableFuture<Suppression> create(CreateSuppressionParams params) {
    return create(params, null);
  }

  /**
   * Suppresses an address: status 201 when new, 200 with the existing entry when it was already
   * listed (see {@code responseInfo()}). {@code POST /suppressions}. The future fails with an
   * {@link IsentException}.
   *
   * @param params the address
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Suppression> create(
      CreateSuppressionParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/suppressions", Suppression.class).body(params), options);
  }

  /**
   * Removes a suppression, by address or id; isent can send to it again. Complaint suppressions
   * cannot be removed (409 {@code conflict}). {@code DELETE /suppressions/{email}}.
   *
   * @param emailOrId the address or the suppression's id
   * @return a future of the removed suppression
   */
  public CompletableFuture<DeletedSuppression> delete(String emailOrId) {
    return delete(emailOrId, null);
  }

  /**
   * Removes a suppression, by address or id; isent can send to it again. Complaint suppressions
   * cannot be removed (409 {@code conflict}). {@code DELETE /suppressions/{email}}. The future
   * fails with an {@link IsentException}.
   *
   * @param emailOrId the address or the suppression's id
   * @param options per-call options, or null
   * @return a future of the removed suppression
   */
  public CompletableFuture<DeletedSuppression> delete(String emailOrId, RequestOptions options) {
    return core.execute(
        Call.delete("/suppressions/" + Call.seg(emailOrId), DeletedSuppression.class), options);
  }
}
