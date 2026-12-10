package dev.isent.models;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/** When to send a broadcast. For {@code broadcasts().send}. */
public final class SendBroadcastParams extends WireParams {
  private SendBroadcastParams(Builder builder) {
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

  /** Builds {@link SendBroadcastParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * When to send it: ISO 8601, or natural language such as {@code "in 1 hour"}. Leave it out to
     * send now.
     *
     * @param scheduledAt the time; null leaves it out
     * @return this builder
     */
    public Builder scheduledAt(String scheduledAt) {
      return set("scheduled_at", scheduledAt);
    }

    /**
     * When to send it: ISO 8601, or natural language such as {@code "in 1 hour"}. Leave it out to
     * send now.
     *
     * @param scheduledAt the time, sent as ISO 8601; null leaves it out
     * @return this builder
     */
    public Builder scheduledAt(Instant scheduledAt) {
      return set("scheduled_at", scheduledAt == null ? null : scheduledAt.toString());
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public SendBroadcastParams build() {
      return new SendBroadcastParams(this);
    }
  }
}
