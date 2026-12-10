package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A contact to create. {@code properties} keep their keys as given. For {@code contacts().create}.
 * Required: {@code email}.
 */
public final class CreateContactParams extends WireParams {
  private CreateContactParams(Builder builder) {
    super(builder.fields);
  }

  /**
   * A builder.
   *
   * @return a new builder
   */
  public static Builder builder() {
    return new Builder(new LinkedHashMap<>());
  }

  /**
   * A builder with these parameters, to change some.
   *
   * @return a new builder
   */
  public Builder toBuilder() {
    return new Builder(copyFields());
  }

  /** Builds {@link CreateContactParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The contact's email address.
     *
     * @param email the value; null leaves it out
     * @return this builder
     */
    public Builder email(String email) {
      return set("email", email);
    }

    /**
     * First name.
     *
     * @param firstName the value; null leaves it out
     * @return this builder
     */
    public Builder firstName(String firstName) {
      return set("first_name", firstName);
    }

    /**
     * Last name.
     *
     * @param lastName the value; null leaves it out
     * @return this builder
     */
    public Builder lastName(String lastName) {
      return set("last_name", lastName);
    }

    /**
     * Unsubscribed from every broadcast.
     *
     * @param unsubscribed the value
     * @return this builder
     */
    public Builder unsubscribed(boolean unsubscribed) {
      return set("unsubscribed", unsubscribed);
    }

    /**
     * Your own fields (string, number, boolean or null values), keys kept as given.
     *
     * @param properties the entries (an empty map is sent empty); null leaves it out
     * @return this builder
     */
    public Builder properties(Map<String, ?> properties) {
      return setMap("properties", properties);
    }

    /**
     * Topic subscriptions.
     *
     * @param topics the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder topics(List<TopicSubscription> topics) {
      return setList("topics", topics);
    }

    /**
     * Segments to add the contact to.
     *
     * @param segmentIds the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder segmentIds(List<String> segmentIds) {
      return setList("segment_ids", segmentIds);
    }

    /**
     * Adds one entry to the properties map, keeping the key as given.
     *
     * @param key the key
     * @param value a string, number, boolean or null
     * @return this builder
     */
    public Builder property(String key, Object value) {
      return put("properties", key, value);
    }

    /**
     * Adds one item to the topics list.
     *
     * @param topic the item
     * @return this builder
     */
    public Builder topic(TopicSubscription topic) {
      return add("topics", topic);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateContactParams build() {
      require("email");
      return new CreateContactParams(this);
    }
  }
}
