package dev.isent;

import dev.isent.models.CreateSuppressionParams;
import dev.isent.models.DeletedSuppression;
import dev.isent.models.ListSuppressionsParams;
import dev.isent.models.Page;
import dev.isent.models.Suppression;

/** Addresses isent will not send to. Get it from {@link IsentClient}. */
public final class SuppressionService {
  private final SuppressionServiceAsync async;

  SuppressionService(SuppressionServiceAsync async) {
    this.async = async;
  }

  /**
   * One page of suppressed addresses, newest first. {@code GET /suppressions}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Suppression> list() {
    return list(null, null);
  }

  /**
   * One page of suppressed addresses, newest first. {@code GET /suppressions}.
   *
   * @param params filters, page size and cursor, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Suppression> list(ListSuppressionsParams params) {
    return list(params, null);
  }

  /**
   * One page of suppressed addresses, newest first. {@code GET /suppressions}.
   *
   * @param params filters, page size and cursor, or null
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Suppression> list(ListSuppressionsParams params, RequestOptions options) {
    return HttpCore.await(async.list(params, options));
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AutoPager<Suppression> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AutoPager<Suppression> iterate(ListSuppressionsParams params) {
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
  public AutoPager<Suppression> iterate(ListSuppressionsParams params, RequestOptions options) {
    ListSuppressionsParams start =
        params == null ? ListSuppressionsParams.builder().build() : params;
    return new AutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Suppression::id,
        start.after().orElse(null));
  }

  /**
   * Suppresses an address: status 201 when new, 200 with the existing entry when it was already
   * listed (see {@code responseInfo()}). {@code POST /suppressions}.
   *
   * @param params the address
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Suppression create(CreateSuppressionParams params) {
    return create(params, null);
  }

  /**
   * Suppresses an address: status 201 when new, 200 with the existing entry when it was already
   * listed (see {@code responseInfo()}). {@code POST /suppressions}.
   *
   * @param params the address
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Suppression create(CreateSuppressionParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * Removes a suppression, by address or id; isent can send to it again. Complaint suppressions
   * cannot be removed (409 {@code conflict}). {@code DELETE /suppressions/{email}}.
   *
   * @param emailOrId the address or the suppression's id
   * @return the removed suppression
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedSuppression delete(String emailOrId) {
    return delete(emailOrId, null);
  }

  /**
   * Removes a suppression, by address or id; isent can send to it again. Complaint suppressions
   * cannot be removed (409 {@code conflict}). {@code DELETE /suppressions/{email}}.
   *
   * @param emailOrId the address or the suppression's id
   * @param options per-call options, or null
   * @return the removed suppression
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedSuppression delete(String emailOrId, RequestOptions options) {
    return HttpCore.await(async.delete(emailOrId, options));
  }
}
