package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Filters and paging for listing suppressions. For {@code suppressions().list}. */
public final class ListSuppressionsParams extends WireParams {
  private ListSuppressionsParams(Builder builder) {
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

  /**
   * Where the page starts: the id set with {@code after}.
   *
   * @return the id, or empty for the first page
   */
  public Optional<String> after() {
    return Optional.ofNullable((String) field("after"));
  }

  /** Builds {@link ListSuppressionsParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * Only suppressions with this reason.
     *
     * @param reason the value; null leaves it out
     * @return this builder
     */
    public Builder reason(SuppressionReason reason) {
      return set("reason", reason);
    }

    /**
     * Addresses that contain this.
     *
     * @param search the value; null leaves it out
     * @return this builder
     */
    public Builder search(String search) {
      return set("search", search);
    }

    /**
     * Items per page, 1 to 100 (default 20).
     *
     * @param limit the value
     * @return this builder
     */
    public Builder limit(int limit) {
      return set("limit", limit);
    }

    /**
     * Start after this id (the last id of the previous page).
     *
     * @param after the value; null leaves it out
     * @return this builder
     */
    public Builder after(String after) {
      return set("after", after);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public ListSuppressionsParams build() {
      return new ListSuppressionsParams(this);
    }
  }
}
