package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** A segment to create. For {@code segments().create}. Required: {@code name}. */
public final class CreateSegmentParams extends WireParams {
  private CreateSegmentParams(Builder builder) {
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

  /** Builds {@link CreateSegmentParams}. */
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
     * Which contacts belong, as a filter object; keys kept as given.
     *
     * @param filter the entries (an empty map is sent empty); null leaves it out
     * @return this builder
     */
    public Builder filter(Map<String, ?> filter) {
      return setMap("filter", filter);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateSegmentParams build() {
      require("name");
      return new CreateSegmentParams(this);
    }
  }
}
