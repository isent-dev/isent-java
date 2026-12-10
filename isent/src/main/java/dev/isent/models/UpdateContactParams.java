package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Changes to a contact. Properties are merged; only the fields you set are sent. For {@code
 * contacts().update}.
 */
public final class UpdateContactParams extends WireParams {
  private UpdateContactParams(Builder builder) {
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

  /** Builds {@link UpdateContactParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * First name; null clears it.
     *
     * @param firstName the value, or null to clear it
     * @return this builder
     */
    public Builder firstName(String firstName) {
      return setNullable("first_name", firstName);
    }

    /**
     * Last name; null clears it.
     *
     * @param lastName the value, or null to clear it
     * @return this builder
     */
    public Builder lastName(String lastName) {
      return setNullable("last_name", lastName);
    }

    /**
     * True unsubscribes from every broadcast.
     *
     * @param unsubscribed the value
     * @return this builder
     */
    public Builder unsubscribed(boolean unsubscribed) {
      return set("unsubscribed", unsubscribed);
    }

    /**
     * Properties to merge (string, number, boolean or null values), keys kept as given.
     *
     * @param properties the entries (an empty map is sent empty); null leaves it out
     * @return this builder
     */
    public Builder properties(Map<String, ?> properties) {
      return setMap("properties", properties);
    }

    /**
     * Topic subscriptions to change.
     *
     * @param topics the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder topics(List<TopicSubscription> topics) {
      return setList("topics", topics);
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
    public UpdateContactParams build() {
      return new UpdateContactParams(this);
    }
  }
}
