package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A webhook endpoint to create. For {@code webhooks().create}. Required: {@code url}, {@code
 * events}.
 */
public final class CreateWebhookParams extends WireParams {
  private CreateWebhookParams(Builder builder) {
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

  /** Builds {@link CreateWebhookParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The HTTPS URL events are POSTed to.
     *
     * @param url the value; null leaves it out
     * @return this builder
     */
    public Builder url(String url) {
      return set("url", url);
    }

    /**
     * The event types to send (see {@link dev.isent.webhooks.WebhookEventTypes}).
     *
     * @param events the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder events(List<String> events) {
      return setList("events", events);
    }

    /**
     * A description, for you.
     *
     * @param description the value; null leaves it out
     * @return this builder
     */
    public Builder description(String description) {
      return set("description", description);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateWebhookParams build() {
      require("url", "events");
      return new CreateWebhookParams(this);
    }
  }
}
