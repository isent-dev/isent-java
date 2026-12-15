package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Filters and paging for listing received emails. For {@code receivedEmails().list}. */
public final class ListReceivedEmailsParams extends WireParams {
  private ListReceivedEmailsParams(Builder builder) {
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

  /** Builds {@link ListReceivedEmailsParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /** Filter by exact envelope recipient, ignoring case. */
    public Builder recipient(String recipient) {
      return set("recipient", recipient);
    }

    /** Search the sender, subject and plain-text body, ignoring case. */
    public Builder query(String query) {
      return set("query", query);
    }

    /** Filter by receiving domain id. */
    public Builder domainId(String domainId) {
      return set("domain_id", domainId);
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
    public ListReceivedEmailsParams build() {
      return new ListReceivedEmailsParams(this);
    }
  }
}
