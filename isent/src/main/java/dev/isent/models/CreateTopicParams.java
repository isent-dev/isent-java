package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** A topic to create. For {@code topics().create}. Required: {@code name}. */
public final class CreateTopicParams extends WireParams {
  private CreateTopicParams(Builder builder) {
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

  /** Builds {@link CreateTopicParams}. */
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
     * What contacts get from it.
     *
     * @param description the value; null leaves it out
     * @return this builder
     */
    public Builder description(String description) {
      return set("description", description);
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
    public CreateTopicParams build() {
      require("name");
      return new CreateTopicParams(this);
    }
  }
}
