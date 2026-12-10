package dev.isent;

import dev.isent.models.ContactTopic;
import dev.isent.models.Page;
import dev.isent.models.TopicSubscription;
import java.util.List;

/** A contact's topic subscriptions. Get it from {@link IsentClient}. */
public final class ContactTopicService {
  private final ContactTopicServiceAsync async;

  ContactTopicService(ContactTopicServiceAsync async) {
    this.async = async;
  }

  /**
   * The contact's subscription to every topic. {@code GET /contacts/{id}/topics}.
   *
   * @param idOrEmail the contact's id or email address
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ContactTopic> list(String idOrEmail) {
    return list(idOrEmail, null);
  }

  /**
   * The contact's subscription to every topic. {@code GET /contacts/{id}/topics}.
   *
   * @param idOrEmail the contact's id or email address
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ContactTopic> list(String idOrEmail, RequestOptions options) {
    return HttpCore.await(async.list(idOrEmail, options));
  }

  /**
   * Subscribes or unsubscribes the contact; answers the subscriptions after the change. {@code
   * PATCH /contacts/{id}/topics}.
   *
   * @param idOrEmail the contact's id or email address
   * @param topics the changes
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ContactTopic> update(String idOrEmail, List<TopicSubscription> topics) {
    return update(idOrEmail, topics, null);
  }

  /**
   * Subscribes or unsubscribes the contact; answers the subscriptions after the change. {@code
   * PATCH /contacts/{id}/topics}.
   *
   * @param idOrEmail the contact's id or email address
   * @param topics the changes
   * @param options per-call options, or null
   * @return the page
   * @throws IsentException when the API answers with an error or the request fails
   */
  public Page<ContactTopic> update(
      String idOrEmail, List<TopicSubscription> topics, RequestOptions options) {
    return HttpCore.await(async.update(idOrEmail, topics, options));
  }
}
