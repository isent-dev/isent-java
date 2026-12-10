package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Changes to a draft broadcast. Only the fields you set are sent. For {@code broadcasts().update}.
 */
public final class UpdateBroadcastParams extends WireParams {
  private UpdateBroadcastParams(Builder builder) {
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

  /** Builds {@link UpdateBroadcastParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The name, for you.
     *
     * @param name the value; null leaves it out
     * @return this builder
     */
    public Builder name(String name) {
      return set("name", name);
    }

    /**
     * The audience segment; null sends to every contact.
     *
     * @param segmentId the value, or null to clear it
     * @return this builder
     */
    public Builder segmentId(String segmentId) {
      return setNullable("segment_id", segmentId);
    }

    /**
     * Limit to contacts subscribed to this topic; null removes the limit.
     *
     * @param topicId the value, or null to clear it
     * @return this builder
     */
    public Builder topicId(String topicId) {
      return setNullable("topic_id", topicId);
    }

    /**
     * A template to take the content from; null for none.
     *
     * @param templateId the value, or null to clear it
     * @return this builder
     */
    public Builder templateId(String templateId) {
      return setNullable("template_id", templateId);
    }

    /**
     * Sender, {@code "Name <address@your-domain>"}; null clears it.
     *
     * @param from the value, or null to clear it
     * @return this builder
     */
    public Builder from(String from) {
      return setNullable("from", from);
    }

    /**
     * Reply-To address; null clears it.
     *
     * @param replyTo the value, or null to clear it
     * @return this builder
     */
    public Builder replyTo(String replyTo) {
      return setNullable("reply_to", replyTo);
    }

    /**
     * The subject.
     *
     * @param subject the value; null leaves it out
     * @return this builder
     */
    public Builder subject(String subject) {
      return set("subject", subject);
    }

    /**
     * The inbox preview text; null clears it.
     *
     * @param previewText the value, or null to clear it
     * @return this builder
     */
    public Builder previewText(String previewText) {
      return setNullable("preview_text", previewText);
    }

    /**
     * The HTML body; null clears it.
     *
     * @param html the value, or null to clear it
     * @return this builder
     */
    public Builder html(String html) {
      return setNullable("html", html);
    }

    /**
     * The plain-text body; null clears it.
     *
     * @param text the value, or null to clear it
     * @return this builder
     */
    public Builder text(String text) {
      return setNullable("text", text);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public UpdateBroadcastParams build() {
      return new UpdateBroadcastParams(this);
    }
  }
}
