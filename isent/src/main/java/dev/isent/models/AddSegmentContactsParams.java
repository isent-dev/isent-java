package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Contacts to add to a segment, by id or email address (up to 1000 of each). For {@code
 * segments().contacts().add}.
 */
public final class AddSegmentContactsParams extends WireParams {
  private AddSegmentContactsParams(Builder builder) {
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

  /** Builds {@link AddSegmentContactsParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * Contact ids.
     *
     * @param contactIds the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder contactIds(List<String> contactIds) {
      return setList("contact_ids", contactIds);
    }

    /**
     * Contact email addresses.
     *
     * @param emails the items (an empty list is sent empty); null leaves it out
     * @return this builder
     */
    public Builder emails(List<String> emails) {
      return setList("emails", emails);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public AddSegmentContactsParams build() {
      return new AddSegmentContactsParams(this);
    }
  }
}
