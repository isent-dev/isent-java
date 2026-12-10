package dev.isent;

import dev.isent.models.CreateSegmentParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.Segment;
import dev.isent.models.UpdateSegmentParams;

/** Groups of contacts to send broadcasts to. Get it from {@link IsentClient}. */
public final class SegmentService {
  private final SegmentServiceAsync async;
  private final SegmentContactService contacts;

  SegmentService(SegmentServiceAsync async) {
    this.async = async;
    this.contacts = new SegmentContactService(async.contacts());
  }

  /**
   * The segmentContact operations.
   *
   * @return the service
   */
  public SegmentContactService contacts() {
    return contacts;
  }

  /**
   * Every segment. {@code GET /segments}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Segment> list() {
    return list(null);
  }

  /**
   * Every segment. {@code GET /segments}.
   *
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Segment> list(RequestOptions options) {
    return HttpCore.await(async.list(options));
  }

  /**
   * Creates a segment. {@code POST /segments}.
   *
   * @param params the segment
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Segment create(CreateSegmentParams params) {
    return create(params, null);
  }

  /**
   * Creates a segment. {@code POST /segments}.
   *
   * @param params the segment
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Segment create(CreateSegmentParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * A segment. {@code GET /segments/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Segment get(String id) {
    return get(id, null);
  }

  /**
   * A segment. {@code GET /segments/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Segment get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }

  /**
   * Changes a segment. {@code PATCH /segments/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Segment update(String id, UpdateSegmentParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a segment. {@code PATCH /segments/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Segment update(String id, UpdateSegmentParams params, RequestOptions options) {
    return HttpCore.await(async.update(id, params, options));
  }

  /**
   * Deletes a segment (not its contacts). {@code DELETE /segments/{id}}.
   *
   * @param id the id
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a segment (not its contacts). {@code DELETE /segments/{id}}.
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
