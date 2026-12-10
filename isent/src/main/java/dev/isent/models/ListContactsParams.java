package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Filters and paging for listing contacts. For {@code contacts().list}. */
public final class ListContactsParams extends WireParams {
  private ListContactsParams(Builder builder) {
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

  /** Builds {@link ListContactsParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * Contacts whose email or name contains this.
     *
     * @param search the value; null leaves it out
     * @return this builder
     */
    public Builder search(String search) {
      return set("search", search);
    }

    /**
     * Contacts in this segment.
     *
     * @param segmentId the value; null leaves it out
     * @return this builder
     */
    public Builder segmentId(String segmentId) {
      return set("segment_id", segmentId);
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
    public ListContactsParams build() {
      return new ListContactsParams(this);
    }
  }
}
