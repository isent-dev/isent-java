package dev.isent;

import dev.isent.models.AddSegmentContactsParams;
import dev.isent.models.SegmentContactRemoved;
import dev.isent.models.SegmentContactsAdded;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * The contacts of a segment. Every method returns a {@link CompletableFuture}. Get it from {@link
 * IsentAsyncClient}.
 */
public final class SegmentContactServiceAsync {
  private final HttpCore core;

  SegmentContactServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Adds contacts to a segment, by id or email address; unknown ones are skipped. {@code POST
   * /segments/{id}/contacts}.
   *
   * @param segmentId the segment's id
   * @param params the contacts
   * @return a future of the result
   */
  public CompletableFuture<SegmentContactsAdded> add(
      String segmentId, AddSegmentContactsParams params) {
    return add(segmentId, params, null);
  }

  /**
   * Adds contacts to a segment, by id or email address; unknown ones are skipped. {@code POST
   * /segments/{id}/contacts}. The future fails with an {@link IsentException}.
   *
   * @param segmentId the segment's id
   * @param params the contacts
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<SegmentContactsAdded> add(
      String segmentId, AddSegmentContactsParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.post("/segments/" + Call.seg(segmentId) + "/contacts", SegmentContactsAdded.class)
            .body(params),
        options);
  }

  /**
   * Removes a contact from a segment. {@code DELETE /segments/{id}/contacts/{contactId}}.
   *
   * @param segmentId the segment's id
   * @param contactId the contact's id
   * @return a future of the result
   */
  public CompletableFuture<SegmentContactRemoved> remove(String segmentId, String contactId) {
    return remove(segmentId, contactId, null);
  }

  /**
   * Removes a contact from a segment. {@code DELETE /segments/{id}/contacts/{contactId}}. The
   * future fails with an {@link IsentException}.
   *
   * @param segmentId the segment's id
   * @param contactId the contact's id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<SegmentContactRemoved> remove(
      String segmentId, String contactId, RequestOptions options) {
    return core.execute(
        Call.delete(
            "/segments/" + Call.seg(segmentId) + "/contacts/" + Call.seg(contactId),
            SegmentContactRemoved.class),
        options);
  }
}
