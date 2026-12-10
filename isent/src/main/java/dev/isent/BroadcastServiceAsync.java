package dev.isent;

import dev.isent.models.Broadcast;
import dev.isent.models.CreateBroadcastParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.ListParams;
import dev.isent.models.Page;
import dev.isent.models.SendBroadcastParams;
import dev.isent.models.UpdateBroadcastParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Marketing email to a segment. Every method returns a {@link CompletableFuture}. Get it from
 * {@link IsentAsyncClient}.
 */
public final class BroadcastServiceAsync {
  private final HttpCore core;

  BroadcastServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * One page of broadcasts, newest first. {@code GET /broadcasts}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Broadcast>> list() {
    return list(null, null);
  }

  /**
   * One page of broadcasts, newest first. {@code GET /broadcasts}.
   *
   * @param params the page size and cursor, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Broadcast>> list(ListParams params) {
    return list(params, null);
  }

  /**
   * One page of broadcasts, newest first. {@code GET /broadcasts}. The future fails with an {@link
   * IsentException}.
   *
   * @param params the page size and cursor, or null
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Broadcast>> list(ListParams params, RequestOptions options) {
    return core.execute(Call.list("/broadcasts", Broadcast.class).query(params), options);
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AsyncAutoPager<Broadcast> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AsyncAutoPager<Broadcast> iterate(ListParams params) {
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
  public AsyncAutoPager<Broadcast> iterate(ListParams params, RequestOptions options) {
    ListParams start = params == null ? ListParams.builder().build() : params;
    return new AsyncAutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Broadcast::id,
        start.after().orElse(null));
  }

  /**
   * Creates a draft broadcast. {@code POST /broadcasts}.
   *
   * @param params the broadcast
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> create(CreateBroadcastParams params) {
    return create(params, null);
  }

  /**
   * Creates a draft broadcast. {@code POST /broadcasts}. The future fails with an {@link
   * IsentException}.
   *
   * @param params the broadcast
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> create(CreateBroadcastParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/broadcasts", Broadcast.class).body(params), options);
  }

  /**
   * A broadcast. {@code GET /broadcasts/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> get(String id) {
    return get(id, null);
  }

  /**
   * A broadcast. {@code GET /broadcasts/{id}}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> get(String id, RequestOptions options) {
    return core.execute(Call.get("/broadcasts/" + Call.seg(id), Broadcast.class), options);
  }

  /**
   * Changes a draft broadcast. {@code PATCH /broadcasts/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> update(String id, UpdateBroadcastParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a draft broadcast. {@code PATCH /broadcasts/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> update(
      String id, UpdateBroadcastParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.patch("/broadcasts/" + Call.seg(id), Broadcast.class).body(params), options);
  }

  /**
   * Deletes a draft broadcast. {@code DELETE /broadcasts/{id}}.
   *
   * @param id the id
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a draft broadcast. {@code DELETE /broadcasts/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id, RequestOptions options) {
    return core.execute(Call.delete("/broadcasts/" + Call.seg(id), DeletedObject.class), options);
  }

  /**
   * Cancels a scheduled broadcast. {@code POST /broadcasts/{id}/cancel}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> cancel(String id) {
    return cancel(id, null);
  }

  /**
   * Cancels a scheduled broadcast. {@code POST /broadcasts/{id}/cancel}. The future fails with an
   * {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> cancel(String id, RequestOptions options) {
    return core.execute(
        Call.post("/broadcasts/" + Call.seg(id) + "/cancel", Broadcast.class), options);
  }

  /**
   * Sends a broadcast now, or schedules it. {@code POST /broadcasts/{id}/send}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> send(String id) {
    return send(id, null, null);
  }

  /**
   * Sends a broadcast now, or schedules it. {@code POST /broadcasts/{id}/send}.
   *
   * @param id the id
   * @param params when to send it, or null to send now
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> send(String id, SendBroadcastParams params) {
    return send(id, params, null);
  }

  /**
   * Sends a broadcast now, or schedules it. {@code POST /broadcasts/{id}/send}. The future fails
   * with an {@link IsentException}.
   *
   * @param id the id
   * @param params when to send it, or null to send now
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Broadcast> send(
      String id, SendBroadcastParams params, RequestOptions options) {
    Call<Broadcast> call = Call.post("/broadcasts/" + Call.seg(id) + "/send", Broadcast.class);
    if (params != null) {
      call.body(params);
    }
    return core.execute(call, options);
  }
}
