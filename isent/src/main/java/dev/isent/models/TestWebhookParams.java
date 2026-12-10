package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Which sample event to synthesize when testing an endpoint. For {@code webhooks().test}. */
public final class TestWebhookParams extends WireParams {
  private TestWebhookParams(Builder builder) {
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

  /** Builds {@link TestWebhookParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * Event type to synthesize (see {@link dev.isent.webhooks.WebhookEventTypes}). Leave it out to
     * use the endpoint's first subscribed event.
     *
     * @param event the event type; null leaves it out
     * @return this builder
     */
    public Builder event(String event) {
      return set("event", event);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public TestWebhookParams build() {
      return new TestWebhookParams(this);
    }
  }
}
