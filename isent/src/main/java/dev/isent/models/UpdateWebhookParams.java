package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Changes to a webhook endpoint. For {@code webhooks().update}. */
public final class UpdateWebhookParams extends WireParams {
  private UpdateWebhookParams(Builder builder) {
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

  /** Builds {@link UpdateWebhookParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The HTTPS URL.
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
     * A description, for you, up to 200 characters; null clears it.
     *
     * @param description the value, or null to clear it
     * @return this builder
     */
    public Builder description(String description) {
      return setNullable("description", description);
    }

    /**
     * Enable or disable the endpoint.
     *
     * @param status the value; null leaves it out
     * @return this builder
     */
    public Builder status(WebhookStatus status) {
      return set("status", status);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public UpdateWebhookParams build() {
      return new UpdateWebhookParams(this);
    }
  }
}
