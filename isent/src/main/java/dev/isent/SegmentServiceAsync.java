package dev.isent;

import dev.isent.models.CreateSegmentParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.Segment;
import dev.isent.models.UpdateSegmentParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Groups of contacts to send broadcasts to. Every method returns a {@link CompletableFuture}. Get
 * it from {@link IsentAsyncClient}.
 */
public final class SegmentServiceAsync {
  private final HttpCore core;
  private final SegmentContactServiceAsync contacts;

  SegmentServiceAsync(HttpCore core) {
    this.core = core;
    this.contacts = new SegmentContactServiceAsync(core);
  }

  /**
   * The segmentContact operations.
   *
   * @return the service
   */
  public SegmentContactServiceAsync contacts() {
    return contacts;
  }

  /**
   * Every segment. {@code GET /segments}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Segment>> list() {
    return list(null);
  }

  /**
   * Every segment. {@code GET /segments}. The future fails with an {@link IsentException}.
   *
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Segment>> list(RequestOptions options) {
    return core.execute(Call.list("/segments", Segment.class), options);
  }

  /**
   * Creates a segment. {@code POST /segments}.
   *
   * @param params the segment
   * @return a future of the result
   */
  public CompletableFuture<Segment> create(CreateSegmentParams params) {
    return create(params, null);
  }

  /**
   * Creates a segment. {@code POST /segments}. The future fails with an {@link IsentException}.
   *
   * @param params the segment
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Segment> create(CreateSegmentParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/segments", Segment.class).body(params), options);
  }

  /**
   * A segment. {@code GET /segments/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Segment> get(String id) {
    return get(id, null);
  }

  /**
   * A segment. {@code GET /segments/{id}}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Segment> get(String id, RequestOptions options) {
    return core.execute(Call.get("/segments/" + Call.seg(id), Segment.class), options);
  }

  /**
   * Changes a segment. {@code PATCH /segments/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Segment> update(String id, UpdateSegmentParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a segment. {@code PATCH /segments/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Segment> update(
      String id, UpdateSegmentParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.patch("/segments/" + Call.seg(id), Segment.class).body(params), options);
  }

  /**
   * Deletes a segment (not its contacts). {@code DELETE /segments/{id}}.
   *
   * @param id the id
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a segment (not its contacts). {@code DELETE /segments/{id}}. The future fails with an
   * {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id, RequestOptions options) {
    return core.execute(Call.delete("/segments/" + Call.seg(id), DeletedObject.class), options);
  }
}
