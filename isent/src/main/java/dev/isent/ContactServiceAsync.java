package dev.isent;

import dev.isent.models.Contact;
import dev.isent.models.CreateContactParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.ListContactsParams;
import dev.isent.models.Page;
import dev.isent.models.UpdateContactParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Your audience. Every method returns a {@link CompletableFuture}. Get it from {@link
 * IsentAsyncClient}.
 */
public final class ContactServiceAsync {
  private final HttpCore core;
  private final ContactTopicServiceAsync topics;

  ContactServiceAsync(HttpCore core) {
    this.core = core;
    this.topics = new ContactTopicServiceAsync(core);
  }

  /**
   * The contactTopic operations.
   *
   * @return the service
   */
  public ContactTopicServiceAsync topics() {
    return topics;
  }

  /**
   * One page of contacts, newest first. {@code GET /contacts}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Contact>> list() {
    return list(null, null);
  }

  /**
   * One page of contacts, newest first. {@code GET /contacts}.
   *
   * @param params filters, page size and cursor, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Contact>> list(ListContactsParams params) {
    return list(params, null);
  }

  /**
   * One page of contacts, newest first. {@code GET /contacts}. The future fails with an {@link
   * IsentException}.
   *
   * @param params filters, page size and cursor, or null
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Contact>> list(ListContactsParams params, RequestOptions options) {
    return core.execute(Call.list("/contacts", Contact.class).query(params), options);
  }

  /**
   * Every item from the first page on, fetched page by page as you go.
   *
   * @return the items
   */
  public AsyncAutoPager<Contact> iterate() {
    return iterate(null, null);
  }

  /**
   * Every item matching {@code params}, fetched page by page as you go.
   *
   * @param params filters, page size and a starting cursor, or null
   * @return the items
   */
  public AsyncAutoPager<Contact> iterate(ListContactsParams params) {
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
  public AsyncAutoPager<Contact> iterate(ListContactsParams params, RequestOptions options) {
    ListContactsParams start = params == null ? ListContactsParams.builder().build() : params;
    return new AsyncAutoPager<>(
        after -> list(start.toBuilder().after(after).build(), options),
        Contact::id,
        start.after().orElse(null));
  }

  /**
   * Creates a contact. {@code POST /contacts}.
   *
   * @param params the contact
   * @return a future of the result
   */
  public CompletableFuture<Contact> create(CreateContactParams params) {
    return create(params, null);
  }

  /**
   * Creates a contact. {@code POST /contacts}. The future fails with an {@link IsentException}.
   *
   * @param params the contact
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Contact> create(CreateContactParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/contacts", Contact.class).body(params), options);
  }

  /**
   * A contact, by id or email address. {@code GET /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @return a future of the result
   */
  public CompletableFuture<Contact> get(String idOrEmail) {
    return get(idOrEmail, null);
  }

  /**
   * A contact, by id or email address. {@code GET /contacts/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param idOrEmail the contact's id or email address
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Contact> get(String idOrEmail, RequestOptions options) {
    return core.execute(Call.get("/contacts/" + Call.seg(idOrEmail), Contact.class), options);
  }

  /**
   * Changes a contact, by id or email address. Properties are merged. {@code PATCH /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Contact> update(String idOrEmail, UpdateContactParams params) {
    return update(idOrEmail, params, null);
  }

  /**
   * Changes a contact, by id or email address. Properties are merged. {@code PATCH /contacts/{id}}.
   * The future fails with an {@link IsentException}.
   *
   * @param idOrEmail the contact's id or email address
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Contact> update(
      String idOrEmail, UpdateContactParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.patch("/contacts/" + Call.seg(idOrEmail), Contact.class).body(params), options);
  }

  /**
   * Deletes a contact, by id or email address. {@code DELETE /contacts/{id}}.
   *
   * @param idOrEmail the contact's id or email address
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String idOrEmail) {
    return delete(idOrEmail, null);
  }

  /**
   * Deletes a contact, by id or email address. {@code DELETE /contacts/{id}}. The future fails with
   * an {@link IsentException}.
   *
   * @param idOrEmail the contact's id or email address
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String idOrEmail, RequestOptions options) {
    return core.execute(
        Call.delete("/contacts/" + Call.seg(idOrEmail), DeletedObject.class), options);
  }
}
