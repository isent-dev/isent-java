package dev.isent;

import dev.isent.models.CreateTemplateParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.Template;
import dev.isent.models.UpdateTemplateParams;

/** Reusable content with variables. Get it from {@link IsentClient}. */
public final class TemplateService {
  private final TemplateServiceAsync async;

  TemplateService(TemplateServiceAsync async) {
    this.async = async;
  }

  /**
   * Every template. {@code GET /templates}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Template> list() {
    return list(null);
  }

  /**
   * Every template. {@code GET /templates}.
   *
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Template> list(RequestOptions options) {
    return HttpCore.await(async.list(options));
  }

  /**
   * Creates a template. {@code POST /templates}.
   *
   * @param params the template
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template create(CreateTemplateParams params) {
    return create(params, null);
  }

  /**
   * Creates a template. {@code POST /templates}.
   *
   * @param params the template
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template create(CreateTemplateParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * A template, by id or alias. {@code GET /templates/{id}}.
   *
   * @param idOrAlias the template's id or alias
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template get(String idOrAlias) {
    return get(idOrAlias, null);
  }

  /**
   * A template, by id or alias. {@code GET /templates/{id}}.
   *
   * @param idOrAlias the template's id or alias
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template get(String idOrAlias, RequestOptions options) {
    return HttpCore.await(async.get(idOrAlias, options));
  }

  /**
   * Changes a template's draft, by id or alias. {@code PATCH /templates/{id}}. The published
   * version is unchanged until you publish. Setting html makes the template an html template
   * (editor html).
   *
   * @param idOrAlias the template's id or alias
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template update(String idOrAlias, UpdateTemplateParams params) {
    return update(idOrAlias, params, null);
  }

  /**
   * Changes a template's draft, by id or alias. {@code PATCH /templates/{id}}. The published
   * version is unchanged until you publish. Setting html makes the template an html template
   * (editor html).
   *
   * @param idOrAlias the template's id or alias
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template update(String idOrAlias, UpdateTemplateParams params, RequestOptions options) {
    return HttpCore.await(async.update(idOrAlias, params, options));
  }

  /**
   * Deletes a template, by id or alias. {@code DELETE /templates/{id}}.
   *
   * @param idOrAlias the template's id or alias
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String idOrAlias) {
    return delete(idOrAlias, null);
  }

  /**
   * Deletes a template, by id or alias. {@code DELETE /templates/{id}}.
   *
   * @param idOrAlias the template's id or alias
   * @param options per-call options, or null
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String idOrAlias, RequestOptions options) {
    return HttpCore.await(async.delete(idOrAlias, options));
  }

  /**
   * Publishes the draft: emails sent with the template use this version. {@code POST
   * /templates/{id}/publish}.
   *
   * @param idOrAlias the template's id or alias
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template publish(String idOrAlias) {
    return publish(idOrAlias, null);
  }

  /**
   * Publishes the draft: emails sent with the template use this version. {@code POST
   * /templates/{id}/publish}.
   *
   * @param idOrAlias the template's id or alias
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Template publish(String idOrAlias, RequestOptions options) {
    return HttpCore.await(async.publish(idOrAlias, options));
  }
}
