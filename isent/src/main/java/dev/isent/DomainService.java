package dev.isent;

import dev.isent.models.CreateDomainParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Domain;
import dev.isent.models.Page;
import dev.isent.models.UpdateDomainParams;

/** Sending domains and their DNS records. Get it from {@link IsentClient}. */
public final class DomainService {
  private final DomainServiceAsync async;

  DomainService(DomainServiceAsync async) {
    this.async = async;
  }

  /**
   * Every domain, without DNS records. {@code GET /domains}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Domain> list() {
    return list(null);
  }

  /**
   * Every domain, without DNS records. {@code GET /domains}.
   *
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Domain> list(RequestOptions options) {
    return HttpCore.await(async.list(options));
  }

  /**
   * Adds a domain; the answer lists the DNS records to publish. {@code POST /domains}.
   *
   * @param params the domain
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain create(CreateDomainParams params) {
    return create(params, null);
  }

  /**
   * Adds a domain; the answer lists the DNS records to publish. {@code POST /domains}.
   *
   * @param params the domain
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain create(CreateDomainParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * A domain with its DNS records. {@code GET /domains/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain get(String id) {
    return get(id, null);
  }

  /**
   * A domain with its DNS records. {@code GET /domains/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }

  /**
   * Changes a domain's settings. {@code PATCH /domains/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain update(String id, UpdateDomainParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a domain's settings. {@code PATCH /domains/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain update(String id, UpdateDomainParams params, RequestOptions options) {
    return HttpCore.await(async.update(id, params, options));
  }

  /**
   * Deletes a domain. {@code DELETE /domains/{id}}. Its queued and scheduled emails are canceled
   * (status canceled, with the reason in error).
   *
   * @param id the id
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a domain. {@code DELETE /domains/{id}}. Its queued and scheduled emails are canceled
   * (status canceled, with the reason in error).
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
   * Checks the domain's DNS records now. {@code POST /domains/{id}/verify}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain verify(String id) {
    return verify(id, null);
  }

  /**
   * Checks the domain's DNS records now. {@code POST /domains/{id}/verify}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Domain verify(String id, RequestOptions options) {
    return HttpCore.await(async.verify(id, options));
  }
}
