package dev.isent;

import dev.isent.models.CreateTemplateParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.Template;
import dev.isent.models.UpdateTemplateParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Reusable content with variables. Every method returns a {@link CompletableFuture}. Get it from
 * {@link IsentAsyncClient}.
 */
public final class TemplateServiceAsync {
  private final HttpCore core;

  TemplateServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Every template. {@code GET /templates}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Template>> list() {
    return list(null);
  }

  /**
   * Every template. {@code GET /templates}. The future fails with an {@link IsentException}.
   *
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Template>> list(RequestOptions options) {
    return core.execute(Call.list("/templates", Template.class), options);
  }

  /**
   * Creates a template. {@code POST /templates}.
   *
   * @param params the template
   * @return a future of the result
   */
  public CompletableFuture<Template> create(CreateTemplateParams params) {
    return create(params, null);
  }

  /**
   * Creates a template. {@code POST /templates}. The future fails with an {@link IsentException}.
   *
   * @param params the template
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Template> create(CreateTemplateParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/templates", Template.class).body(params), options);
  }

  /**
   * A template, by id or alias. {@code GET /templates/{id}}.
   *
   * @param idOrAlias the template's id or alias
   * @return a future of the result
   */
  public CompletableFuture<Template> get(String idOrAlias) {
    return get(idOrAlias, null);
  }

  /**
   * A template, by id or alias. {@code GET /templates/{id}}. The future fails with an {@link
   * IsentException}.
   *
   * @param idOrAlias the template's id or alias
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Template> get(String idOrAlias, RequestOptions options) {
    return core.execute(Call.get("/templates/" + Call.seg(idOrAlias), Template.class), options);
  }

  /**
   * Changes a template's draft, by id or alias. {@code PATCH /templates/{id}}. The published
   * version is unchanged until you publish. Setting html makes the template an html template
   * (editor html).
   *
   * @param idOrAlias the template's id or alias
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Template> update(String idOrAlias, UpdateTemplateParams params) {
    return update(idOrAlias, params, null);
  }

  /**
   * Changes a template's draft, by id or alias. {@code PATCH /templates/{id}}. The published
   * version is unchanged until you publish. Setting html makes the template an html template
   * (editor html). The future fails with an {@link IsentException}.
   *
   * @param idOrAlias the template's id or alias
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Template> update(
      String idOrAlias, UpdateTemplateParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(
        Call.patch("/templates/" + Call.seg(idOrAlias), Template.class).body(params), options);
  }

  /**
   * Deletes a template, by id or alias. {@code DELETE /templates/{id}}.
   *
   * @param idOrAlias the template's id or alias
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String idOrAlias) {
    return delete(idOrAlias, null);
  }

  /**
   * Deletes a template, by id or alias. {@code DELETE /templates/{id}}. The future fails with an
   * {@link IsentException}.
   *
   * @param idOrAlias the template's id or alias
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String idOrAlias, RequestOptions options) {
    return core.execute(
        Call.delete("/templates/" + Call.seg(idOrAlias), DeletedObject.class), options);
  }

  /**
   * Publishes the draft: emails sent with the template use this version. {@code POST
   * /templates/{id}/publish}.
   *
   * @param idOrAlias the template's id or alias
   * @return a future of the result
   */
  public CompletableFuture<Template> publish(String idOrAlias) {
    return publish(idOrAlias, null);
  }

  /**
   * Publishes the draft: emails sent with the template use this version. {@code POST
   * /templates/{id}/publish}. The future fails with an {@link IsentException}.
   *
   * @param idOrAlias the template's id or alias
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Template> publish(String idOrAlias, RequestOptions options) {
    return core.execute(
        Call.post("/templates/" + Call.seg(idOrAlias) + "/publish", Template.class), options);
  }
}
