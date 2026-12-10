package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Changes to a template's draft. Only the fields you set are sent; an empty variable list clears
 * them. For {@code templates().update}.
 */
public final class UpdateTemplateParams extends WireParams {
  private UpdateTemplateParams(Builder builder) {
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

  /** Builds {@link UpdateTemplateParams}. */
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
     * The alias; null removes it.
     *
     * @param alias the value, or null to clear it
     * @return this builder
     */
    public Builder alias(String alias) {
      return setNullable("alias", alias);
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
     * The preheader inbox lists show after the subject (up to 500 characters); sends add it to the
     * top of the html, hidden. Null clears it.
     *
     * @param previewText the value, or null to clear it
     * @return this builder
     */
    public Builder previewText(String previewText) {
      return setNullable("preview_text", previewText);
    }

    /**
     * Default sender; null clears it.
     *
     * @param from the value, or null to clear it
     * @return this builder
     */
    public Builder from(String from) {
      return setNullable("from", from);
    }

    /**
     * Default Reply-To; null clears it.
     *
     * @param replyTo the value, or null to clear it
     * @return this builder
     */
    public Builder replyTo(String replyTo) {
      return setNullable("reply_to", replyTo);
    }

    /**
     * The HTML body. Setting it makes the template an html template (editor {@code html}).
     *
     * @param html the value; null leaves it out
     * @return this builder
     */
    public Builder html(String html) {
      return set("html", html);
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
     * The variables (replaces the list; an empty list removes them all).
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
    public UpdateTemplateParams build() {
      return new UpdateTemplateParams(this);
    }
  }
}
