package dev.isent;

import dev.isent.models.AddSegmentContactsParams;
import dev.isent.models.SegmentContactRemoved;
import dev.isent.models.SegmentContactsAdded;

/** The contacts of a segment. Get it from {@link IsentClient}. */
public final class SegmentContactService {
  private final SegmentContactServiceAsync async;

  SegmentContactService(SegmentContactServiceAsync async) {
    this.async = async;
  }

  /**
   * Adds contacts to a segment, by id or email address; unknown ones are skipped. {@code POST
   * /segments/{id}/contacts}.
   *
   * @param segmentId the segment's id
   * @param params the contacts
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SegmentContactsAdded add(String segmentId, AddSegmentContactsParams params) {
    return add(segmentId, params, null);
  }

  /**
   * Adds contacts to a segment, by id or email address; unknown ones are skipped. {@code POST
   * /segments/{id}/contacts}.
   *
   * @param segmentId the segment's id
   * @param params the contacts
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SegmentContactsAdded add(
      String segmentId, AddSegmentContactsParams params, RequestOptions options) {
    return HttpCore.await(async.add(segmentId, params, options));
  }

  /**
   * Removes a contact from a segment. {@code DELETE /segments/{id}/contacts/{contactId}}.
   *
   * @param segmentId the segment's id
   * @param contactId the contact's id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SegmentContactRemoved remove(String segmentId, String contactId) {
    return remove(segmentId, contactId, null);
  }

  /**
   * Removes a contact from a segment. {@code DELETE /segments/{id}/contacts/{contactId}}.
   *
   * @param segmentId the segment's id
   * @param contactId the contact's id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public SegmentContactRemoved remove(String segmentId, String contactId, RequestOptions options) {
    return HttpCore.await(async.remove(segmentId, contactId, options));
  }
}
