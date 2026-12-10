package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** Changes to a segment. For {@code segments().update}. */
public final class UpdateSegmentParams extends WireParams {
  private UpdateSegmentParams(Builder builder) {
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

  /** Builds {@link UpdateSegmentParams}. */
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
     * The filter object (keys kept as given); null removes it.
     *
     * @param filter the entries, or null to remove it
     * @return this builder
     */
    public Builder filter(Map<String, ?> filter) {
      return filter == null ? setNullable("filter", null) : setMap("filter", filter);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public UpdateSegmentParams build() {
      return new UpdateSegmentParams(this);
    }
  }
}
