package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A template to create. For {@code templates().create}. Required: {@code name}. */
public final class CreateTemplateParams extends WireParams {
  private CreateTemplateParams(Builder builder) {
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

  /** Builds {@link CreateTemplateParams}. */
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
     * A stable alias to send with, such as {@code welcome}.
     *
     * @param alias the value; null leaves it out
     * @return this builder
     */
    public Builder alias(String alias) {
      return set("alias", alias);
    }

    /**
     * The subject, with variables.
     *
     * @param subject the value; null leaves it out
     * @return this builder
     */
    public Builder subject(String subject) {
      return set("subject", subject);
    }

    /**
     * The preheader inbox lists show after the subject (up to 500 characters); sends add it to the
     * top of the html, hidden.
     *
     * @param previewText the value; null leaves it out
     * @return this builder
     */
    public Builder previewText(String previewText) {
      return set("preview_text", previewText);
    }

    /**
     * Default sender.
     *
     * @param from the value; null leaves it out
     * @return this builder
     */
    public Builder from(String from) {
      return set("from", from);
    }

    /**
     * Default Reply-To.
     *
     * @param replyTo the value; null leaves it out
     * @return this builder
     */
    public Builder replyTo(String replyTo) {
      return set("reply_to", replyTo);
    }

    /**
     * The HTML body, with variables such as {@code {{first_name}}}.
     *
     * @param html the value; null leaves it out
     * @return this builder
     */
    public Builder html(String html) {
      return set("html", html);
    }

    /**
     * The plain-text body.
     *
     * @param text the value; null leaves it out
     * @return this builder
     */
    public Builder text(String text) {
      return set("text", text);
    }

    /**
     * The variables, with their types, fallbacks and whether sends must pass them.
     *
     * @param variables the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder variables(List<TemplateVariable> variables) {
      return setList("variables", variables);
    }

    /**
     * Adds one item to the variables list.
     *
     * @param variable the item
     * @return this builder
     */
    public Builder variable(TemplateVariable variable) {
      return add("variables", variable);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateTemplateParams build() {
      require("name");
      return new CreateTemplateParams(this);
    }
  }
}
