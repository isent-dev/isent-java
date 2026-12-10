package dev.isent;

import dev.isent.models.ContactTopic;
import dev.isent.models.Page;
import dev.isent.models.TopicSubscription;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * A contact's topic subscriptions. Every method returns a {@link CompletableFuture}. Get it from
 * {@link IsentAsyncClient}.
 */
public final class ContactTopicServiceAsync {
  private final HttpCore core;

  ContactTopicServiceAsync(HttpCore core) {
    this.core = core;
  }

  /**
   * The contact's subscription to every topic. {@code GET /contacts/{id}/topics}.
   *
   * @param idOrEmail the contact's id or email address
   * @return a future of the page
   */
  public CompletableFuture<Page<ContactTopic>> list(String idOrEmail) {
    return list(idOrEmail, null);
  }

  /**
   * The contact's subscription to every topic. {@code GET /contacts/{id}/topics}. The future fails
   * with an {@link IsentException}.
   *
   * @param idOrEmail the contact's id or email address
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<ContactTopic>> list(String idOrEmail, RequestOptions options) {
    return core.execute(
        Call.list("/contacts/" + Call.seg(idOrEmail) + "/topics", ContactTopic.class), options);
  }

  /**
   * Subscribes or unsubscribes the contact; answers the subscriptions after the change. {@code
   * PATCH /contacts/{id}/topics}.
   *
   * @param idOrEmail the contact's id or email address
   * @param topics the changes
   * @return a future of the page
   */
  public CompletableFuture<Page<ContactTopic>> update(
      String idOrEmail, List<TopicSubscription> topics) {
    return update(idOrEmail, topics, null);
  }

  /**
   * Subscribes or unsubscribes the contact; answers the subscriptions after the change. {@code
   * PATCH /contacts/{id}/topics}. The future fails with an {@link IsentException}.
   *
   * @param idOrEmail the contact's id or email address
   * @param topics the changes
   * @param options per-call options, or null
   * @return a future of the page
   */
  public CompletableFuture<Page<ContactTopic>> update(
      String idOrEmail, List<TopicSubscription> topics, RequestOptions options) {
    Objects.requireNonNull(topics, "topics");
    return core.execute(
        Call.patchList("/contacts/" + Call.seg(idOrEmail) + "/topics", ContactTopic.class)
            .body(topics),
        options);
  }
}
