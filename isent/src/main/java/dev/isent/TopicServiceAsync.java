package dev.isent;

import dev.isent.models.CreateTopicParams;
import dev.isent.models.DeletedObject;
import dev.isent.models.Page;
import dev.isent.models.Topic;
import dev.isent.models.UpdateTopicParams;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Subscription preferences. Every method returns a {@link CompletableFuture}. Get it from {@link
 * IsentAsyncClient}.
 */
public final class TopicServiceAsync {
  private final HttpCore core;

  TopicServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * Every topic. {@code GET /topics}.
   *
   * @return a future of the page
   */
  public CompletableFuture<Page<Topic>> list() {
    return list(null);
  }

  /**
   * Every topic. {@code GET /topics}. The future fails with an {@link IsentException}.
   *
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<Topic>> list(RequestOptions options) {
    return core.execute(Call.list("/topics", Topic.class), options);
  }

  /**
   * Creates a topic. {@code POST /topics}.
   *
   * @param params the topic
   * @return a future of the result
   */
  public CompletableFuture<Topic> create(CreateTopicParams params) {
    return create(params, null);
  }

  /**
   * Creates a topic. {@code POST /topics}. The future fails with an {@link IsentException}.
   *
   * @param params the topic
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Topic> create(CreateTopicParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.post("/topics", Topic.class).body(params), options);
  }

  /**
   * A topic. {@code GET /topics/{id}}.
   *
   * @param id the id
   * @return a future of the result
   */
  public CompletableFuture<Topic> get(String id) {
    return get(id, null);
  }

  /**
   * A topic. {@code GET /topics/{id}}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Topic> get(String id, RequestOptions options) {
    return core.execute(Call.get("/topics/" + Call.seg(id), Topic.class), options);
  }

  /**
   * Changes a topic. {@code PATCH /topics/{id}}.
   *
   * @param id the id
   * @param params the changes
   * @return a future of the result
   */
  public CompletableFuture<Topic> update(String id, UpdateTopicParams params) {
    return update(id, params, null);
  }

  /**
   * Changes a topic. {@code PATCH /topics/{id}}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param params the changes
   * @param options per-call options, or null
   * @return a future of the result
   */
  public CompletableFuture<Topic> update(
      String id, UpdateTopicParams params, RequestOptions options) {
    Objects.requireNonNull(params, "params");
    return core.execute(Call.patch("/topics/" + Call.seg(id), Topic.class).body(params), options);
  }

  /**
   * Deletes a topic. {@code DELETE /topics/{id}}.
   *
   * @param id the id
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id) {
    return delete(id, null);
  }

  /**
   * Deletes a topic. {@code DELETE /topics/{id}}. The future fails with an {@link IsentException}.
   *
   * @param id the id
   * @param options per-call options, or null
   * @return a future of the deleted object's id
   */
  public CompletableFuture<DeletedObject> delete(String id, RequestOptions options) {
    return core.execute(Call.delete("/topics/" + Call.seg(id), DeletedObject.class), options);
  }
}
