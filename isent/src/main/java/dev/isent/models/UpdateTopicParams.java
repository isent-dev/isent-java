package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Changes to a topic. For {@code topics().update}. */
public final class UpdateTopicParams extends WireParams {
  private UpdateTopicParams(Builder builder) {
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

  /** Builds {@link UpdateTopicParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The name.
     *
     * @param name the value; null leaves it out
     * @return this builder
     */
    public Builder name(String name) {
      return set("name", name);
    }

    /**
     * What contacts get from it; null clears it.
     *
     * @param description the value, or null to clear it
     * @return this builder
     */
    public Builder description(String description) {
      return setNullable("description", description);
    }

    /**
     * Whether contacts start in or out.
     *
     * @param defaultSubscription the value; null leaves it out
     * @return this builder
     */
    public Builder defaultSubscription(DefaultSubscription defaultSubscription) {
      return set("default_subscription", defaultSubscription);
    }

    /**
     * Whether contacts see it on the preferences page.
     *
     * @param visibility the value; null leaves it out
     * @return this builder
     */
    public Builder visibility(TopicVisibility visibility) {
      return set("visibility", visibility);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public UpdateTopicParams build() {
      return new UpdateTopicParams(this);
    }
  }
}
