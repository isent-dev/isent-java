package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * An event that starts automations. {@code payload} keeps its keys as given. For {@code
 * events().send}. Required: {@code event}.
 */
public final class SendEventParams extends WireParams {
  private SendEventParams(Builder builder) {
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

  /** Builds {@link SendEventParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The event name, such as {@code user.signed_up}.
     *
     * @param event the value; null leaves it out
     * @return this builder
     */
    public Builder event(String event) {
      return set("event", event);
    }

    /**
     * The contact the event is about.
     *
     * @param contactId the value; null leaves it out
     * @return this builder
     */
    public Builder contactId(String contactId) {
      return set("contact_id", contactId);
    }

    /**
     * Or the contact's email address; an unknown address becomes a new contact.
     *
     * @param email the value; null leaves it out
     * @return this builder
     */
    public Builder email(String email) {
      return set("email", email);
    }

    /**
     * Data for the automation's blocks (up to 16 KB), keys kept as given.
     *
     * @param payload the entries (an empty map is sent empty); null leaves it out
     * @return this builder
     */
    public Builder payload(Map<String, ?> payload) {
      return setMap("payload", payload);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public SendEventParams build() {
      require("event");
      return new SendEventParams(this);
    }
  }
}
