package dev.isent;

import dev.isent.models.CreateTopicParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.Topic;
import dev.isent.models.UpdateTopicParams;

/** Subscription preferences. Get it from {@link IsentClient}. */
public final class TopicService {
  private final TopicServiceAsync async;

  TopicService(TopicServiceAsync async) {
    this.async = async;
  }

  /**
   * Every topic. {@code GET /topics}.
   *
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Topic> list() {
    return list(null);
  }

  /**
   * Every topic. {@code GET /topics}.
   *
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<Topic> list(RequestOptions options) {
    return HttpCore.await(async.list(options));
  }

  /**
   * Creates a topic. {@code POST /topics}.
   *
   * @param params the topic
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Topic create(CreateTopicParams params) {
    return create(params, null);
  }

  /**
   * Creates a topic. {@code POST /topics}.
   *
   * @param params the topic
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Topic create(CreateTopicParams params, RequestOptions options) {
    return HttpCore.await(async.create(params, options));
  }

  /**
   * A topic. {@code GET /topics/{id}}.
   *
   * @param id the id
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Topic get(String id) {
    return get(id, null);
  }

  /**
   * A topic. {@code GET /topics/{id}}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Topic get(String id, RequestOptions options) {
    return HttpCore.await(async.get(id, options));
  }

  /**
   * Changes a topic. {@code PATCH /topics/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Topic update(String id, UpdateTopicParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a topic. {@code PATCH /topics/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return the result
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Topic update(String id, UpdateTopicParams params, RequestOptions options) {
    return HttpCore.await(async.update(id, params, options));
  }

  /**
   * Deletes a topic. {@code DELETE /topics/{id}}.
   *
   * @param id the id
   * @return the deleted object's id
   * @throws IsentException when the API answers with an error or the request fails
   */
  public DeletedObject delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a topic. {@code DELETE /topics/{id}}.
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
