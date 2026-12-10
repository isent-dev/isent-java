package dev.isent;

import dev.isent.models.CreateDomainParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Domain;
import dev.isent.models.Page;
import dev.isent.models.UpdateDomainParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Sending domains and their DNS records. Every method returns a {@link CompletableFuture}. Get it
 * from {@link IsentAsyncClient}.
 */
public final class DomainServiceAsync {
  private final HttpCore core;

  DomainServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Every domain, without DNS records. {@code GET /domains}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Domain>> list() {
    return list(null);
  }

  /**
   * Every domain, without DNS records. {@code GET /domains}. The future fails with an {@link
   * IsentException}.
   *
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Domain>> list(RequestOptions options) {
    return core.execute(Call.list("/domains", Domain.class), options);
  }

  /**
   * Adds a domain; the answer lists the DNS records to publish. {@code POST /domains}.
   *
   * @param params the domain
   * @return a future of the result
   */
  public CompletableFuture<Domain> create(CreateDomainParams params) {
    return create(params, null);
  }

  /**
   * Adds a domain; the answer lists the DNS records to publish. {@code POST /domains}. The future
   * fails with an {@link IsentException}.
   *
   * @param params the domain
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Domain> create(CreateDomainParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/domains", Domain.class).body(params), options);
  }

  /**
   * A domain with its DNS records. {@code GET /domains/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Domain> get(String id) {
    return get(id, null);
  }

  /**
   * A domain with its DNS records. {@code GET /domains/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Domain> get(String id, RequestOptions options) {
    return core.execute(Call.get("/domains/" + Call.seg(id), Domain.class), options);
  }

  /**
   * Changes a domain's settings. {@code PATCH /domains/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Domain> update(String id, UpdateDomainParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a domain's settings. {@code PATCH /domains/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Domain> update(
      String id, UpdateDomainParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.patch("/domains/" + Call.seg(id), Domain.class).body(params), options);
  }

  /**
   * Deletes a domain. {@code DELETE /domains/{id}}. Its queued and scheduled emails are canceled
   * (status canceled, with the reason in error).
   *
   * @param id the id
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a domain. {@code DELETE /domains/{id}}. Its queued and scheduled emails are canceled
   * (status canceled, with the reason in error). The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id, RequestOptions options) {
    return core.execute(Call.delete("/domains/" + Call.seg(id), DeletedObject.class), options);
  }

  /**
   * Checks the domain's DNS records now. {@code POST /domains/{id}/verify}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Domain> verify(String id) {
    return verify(id, null);
  }

  /**
   * Checks the domain's DNS records now. {@code POST /domains/{id}/verify}. The future fails with
   * an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Domain> verify(String id, RequestOptions options) {
    return core.execute(Call.post("/domains/" + Call.seg(id) + "/verify", Domain.class), options);
  }
}
