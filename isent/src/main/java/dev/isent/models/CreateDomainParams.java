package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** A sending domain to add. For {@code domains().create}. Required: {@code name}. */
public final class CreateDomainParams extends WireParams {
  private CreateDomainParams(Builder builder) {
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

  /** Builds {@link CreateDomainParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The domain, such as {@code mail.acme.com}.
     *
     * @param name the value; null leaves it out
     * @return this builder
     */
    public Builder name(String name) {
      return set("name", name);
    }

    /**
     * A sending region, such as {@code us-east-1} (default: the first region isent sends from).
     *
     * @param region the value; null leaves it out
     * @return this builder
     */
    public Builder region(String region) {
      return set("region", region);
    }

    /**
     * The MAIL FROM subdomain (default {@code send}).
     *
     * @param returnPath the value; null leaves it out
     * @return this builder
     */
    public Builder returnPath(String returnPath) {
      return set("return_path", returnPath);
    }

    /**
     * Track opens.
     *
     * @param openTracking the value
     * @return this builder
     */
    public Builder openTracking(boolean openTracking) {
      return set("open_tracking", openTracking);
    }

    /**
     * Track clicks.
     *
     * @param clickTracking the value
     * @return this builder
     */
    public Builder clickTracking(boolean clickTracking) {
      return set("click_tracking", clickTracking);
    }

    /**
     * Whether email may fall back to an unencrypted connection.
     *
     * @param tls the value; null leaves it out
     * @return this builder
     */
    public Builder tls(TlsMode tls) {
      return set("tls", tls);
    }

    /**
     * Subdomain for branded open and click tracking links, such as {@code links}.
     *
     * @param trackingSubdomain the value; null leaves it out
     * @return this builder
     */
    public Builder trackingSubdomain(String trackingSubdomain) {
      return set("tracking_subdomain", trackingSubdomain);
    }

    /**
     * Receive email on this domain.
     *
     * @param receiving the value
     * @return this builder
     */
    public Builder receiving(boolean receiving) {
      return set("receiving", receiving);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateDomainParams build() {
      require("name");
      return new CreateDomainParams(this);
    }
  }
}
