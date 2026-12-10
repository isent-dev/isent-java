package dev.isent;

import dev.isent.models.Contact;
import dev.isent.models.CreateContactParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.ListContactsParams;
import dev.isent.models.Page;
import dev.isent.models.UpdateContactParams;

/** Your audience. Get it from {@link IsentClient}. */
public final class ContactService {
  private final ContactServiceAsync async;
  private final ContactTopicService topics;

  ContactService(ContactServiceAsync async) {
    this.async = async;
    this.topics = new ContactTopicService(async.topics());
  }

  /**
   * The contactTopic operations.
   *
   * @return the service
   */
  public ContactTopicService topics() {
    return topics;
  }

  /**
   * One page of contacts, newest first. {@code GET /contacts}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Contact> list() {
    return list(null, null);
  }

  /**
   * One page of contacts, newest first. {@code GET /contacts}.
   *
   * @param params filters, page size and cursor, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Contact> list(ListContactsParams params) {
    return list(params, null);
  }

  /**
   * One page of contacts, newest first. {@code GET /contacts}.
   *
   * @param params filters, page size and cursor, or null
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Contact> list(ListContactsParams params, RequestOptions options) {
    return HttpCore.await(async.list(params, options));
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AutoPager<Contact> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AutoPager<Contact> iterate(ListContactsParams params) {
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
  public AutoPager<Contact> iterate(ListContactsParams params, RequestOptions options) {
    ListContactsParams start = params == null ? ListContactsParams.builder().build() : params;
    return new AutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Contact::id,
        start.after().orElse(null));
  }

  /**
   * Creates a contact. {@code POST /contacts}.
   *
   * @param params the contact
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Contact create(CreateContactParams params) {
    return create(params, null);
  }

  /**
   * Creates a contact. {@code POST /contacts}.
   *
   * @param params the contact
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Contact create(CreateContactParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * A contact, by id or email address. {@code GET /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Contact get(String idOrEmail) {
    return get(idOrEmail, null);
  }

  /**
   * A contact, by id or email address. {@code GET /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Contact get(String idOrEmail, RequestOptions options) {
    return HttpCore.await(async.get(idOrEmail, options));
  }

  /**
   * Changes a contact, by id or email address. Properties are merged. {@code PATCH /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Contact update(String idOrEmail, UpdateContactParams params) {
    return update(idOrEmail, params, null);
  }

  /**
   * Changes a contact, by id or email address. Properties are merged. {@code PATCH /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Contact update(String idOrEmail, UpdateContactParams params, RequestOptions options) {
    return HttpCore.await(async.update(idOrEmail, params, options));
  }

  /**
   * Deletes a contact, by id or email address. {@code DELETE /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String idOrEmail) {
    return delete(idOrEmail, null);
  }

  /**
   * Deletes a contact, by id or email address. {@code DELETE /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @param options per-call options, or null
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String idOrEmail, RequestOptions options) {
    return HttpCore.await(async.delete(idOrEmail, options));
  }
}
