package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** An address to suppress. For {@code suppressions().create}. Required: {@code email}. */
public final class CreateSuppressionParams extends WireParams {
  private CreateSuppressionParams(Builder builder) {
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

  /** Builds {@link CreateSuppressionParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The address.
     *
     * @param email the value; null leaves it out
     * @return this builder
     */
    public Builder email(String email) {
      return set("email", email);
    }

    /**
     * Why, for you.
     *
     * @param detail the value; null leaves it out
     * @return this builder
     */
    public Builder detail(String detail) {
      return set("detail", detail);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateSuppressionParams build() {
      require("email");
      return new CreateSuppressionParams(this);
    }
  }
}
