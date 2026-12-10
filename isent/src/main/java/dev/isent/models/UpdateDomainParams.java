package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Changes to a domain's settings. Only the fields you set are sent. For {@code domains().update}.
 */
public final class UpdateDomainParams extends WireParams {
  private UpdateDomainParams(Builder builder) {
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

  /** Builds {@link UpdateDomainParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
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
     * Subdomain for branded open and click tracking links; null removes it.
     *
     * @param trackingSubdomain the value, or null to remove it
     * @return this builder
     */
    public Builder trackingSubdomain(String trackingSubdomain) {
      return setNullable("tracking_subdomain", trackingSubdomain);
    }

    /**
     * Send from this domain.
     *
     * @param sending the value
     * @return this builder
     */
    public Builder sending(boolean sending) {
      return set("sending", sending);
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
     * Send from the shared pool or the team's dedicated IP in the domain's region.
     *
     * @param ipPool the value; null leaves it out
     * @return this builder
     */
    public Builder ipPool(IpPool ipPool) {
      return set("ip_pool", ipPool);
    }

    /**
     * A dedicated IP of this team in the domain's region; null clears it.
     *
     * @param dedicatedIpId the value, or null to clear it
     * @return this builder
     */
    public Builder dedicatedIpId(String dedicatedIpId) {
      return setNullable("dedicated_ip_id", dedicatedIpId);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public UpdateDomainParams build() {
      return new UpdateDomainParams(this);
    }
  }
}
