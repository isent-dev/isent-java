package dev.isent;

import dev.isent.models.Broadcast;
import dev.isent.models.CreateBroadcastParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.ListParams;
import dev.isent.models.Page;
import dev.isent.models.SendBroadcastParams;
import dev.isent.models.UpdateBroadcastParams;

/** Marketing email to a segment. Get it from {@link IsentClient}. */
public final class BroadcastService {
  private final BroadcastServiceAsync async;

  BroadcastService(BroadcastServiceAsync async) {
    this.async = async;
  }

  /**
   * One page of broadcasts, newest first. {@code GET /broadcasts}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Broadcast> list() {
    return list(null, null);
  }

  /**
   * One page of broadcasts, newest first. {@code GET /broadcasts}.
   *
   * @param params the page size and cursor, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Broadcast> list(ListParams params) {
    return list(params, null);
  }

  /**
   * One page of broadcasts, newest first. {@code GET /broadcasts}.
   *
   * @param params the page size and cursor, or null
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Broadcast> list(ListParams params, RequestOptions options) {
    return HttpCore.await(async.list(params, options));
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AutoPager<Broadcast> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AutoPager<Broadcast> iterate(ListParams params) {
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
  public AutoPager<Broadcast> iterate(ListParams params, RequestOptions options) {
    ListParams start = params == null ? ListParams.builder().build() : params;
    return new AutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Broadcast::id,
        start.after().orElse(null));
  }

  /**
   * Creates a draft broadcast. {@code POST /broadcasts}.
   *
   * @param params the broadcast
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast create(CreateBroadcastParams params) {
    return create(params, null);
  }

  /**
   * Creates a draft broadcast. {@code POST /broadcasts}.
   *
   * @param params the broadcast
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast create(CreateBroadcastParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * A broadcast. {@code GET /broadcasts/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast get(String id) {
    return get(id, null);
  }

  /**
   * A broadcast. {@code GET /broadcasts/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }

  /**
   * Changes a draft broadcast. {@code PATCH /broadcasts/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast update(String id, UpdateBroadcastParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a draft broadcast. {@code PATCH /broadcasts/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast update(String id, UpdateBroadcastParams params, RequestOptions options) {
    return HttpCore.await(async.update(id, params, options));
  }

  /**
   * Deletes a draft broadcast. {@code DELETE /broadcasts/{id}}.
   *
   * @param id the id
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a draft broadcast. {@code DELETE /broadcasts/{id}}.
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
   * Cancels a scheduled broadcast. {@code POST /broadcasts/{id}/cancel}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast cancel(String id) {
    return cancel(id, null);
  }

  /**
   * Cancels a scheduled broadcast. {@code POST /broadcasts/{id}/cancel}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast cancel(String id, RequestOptions options) {
    return HttpCore.await(async.cancel(id, options));
  }

  /**
   * Sends a broadcast now, or schedules it. {@code POST /broadcasts/{id}/send}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast send(String id) {
    return send(id, null, null);
  }

  /**
   * Sends a broadcast now, or schedules it. {@code POST /broadcasts/{id}/send}.
   *
   * @param id the id
   * @param params when to send it, or null to send now
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast send(String id, SendBroadcastParams params) {
    return send(id, params, null);
  }

  /**
   * Sends a broadcast now, or schedules it. {@code POST /broadcasts/{id}/send}.
   *
   * @param id the id
   * @param params when to send it, or null to send now
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Broadcast send(String id, SendBroadcastParams params, RequestOptions options) {
    return HttpCore.await(async.send(id, params, options));
  }
}
