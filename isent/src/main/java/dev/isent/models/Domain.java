package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** A sending domain. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Domain extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("status")
  private final DomainStatus status;

  @JsonProperty("region")
  private final String region;

  @JsonProperty("sending")
  private final boolean sending;

  @JsonProperty("receiving")
  private final boolean receiving;

  @JsonProperty("dns_provider")
  private final String dnsProvider;

  @JsonProperty("open_tracking")
  private final boolean openTracking;

  @JsonProperty("click_tracking")
  private final boolean clickTracking;

  @JsonProperty("tls")
  private final TlsMode tls;

  @JsonProperty("tracking_subdomain")
  private final String trackingSubdomain;

  @JsonProperty("return_path")
  private final String returnPath;

  @JsonProperty("ip_pool")
  private final IpPool ipPool;

  @JsonProperty("dedicated_ip_id")
  private final String dedicatedIpId;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonProperty("last_checked_at")
  private final Instant lastCheckedAt;

  @JsonProperty("verified_at")
  private final Instant verifiedAt;

  @JsonProperty("records")
  private final List<DnsRecord> records;

  @JsonCreator
  Domain(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("status") DomainStatus status,
      @JsonProperty("region") String region,
      @JsonProperty("sending") Boolean sending,
      @JsonProperty("receiving") Boolean receiving,
      @JsonProperty("dns_provider") String dnsProvider,
      @JsonProperty("open_tracking") Boolean openTracking,
      @JsonProperty("click_tracking") Boolean clickTracking,
      @JsonProperty("tls") TlsMode tls,
      @JsonProperty("tracking_subdomain") String trackingSubdomain,
      @JsonProperty("return_path") String returnPath,
      @JsonProperty("ip_pool") IpPool ipPool,
      @JsonProperty("dedicated_ip_id") String dedicatedIpId,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("last_checked_at") Instant lastCheckedAt,
      @JsonProperty("verified_at") Instant verifiedAt,
      @JsonProperty("records") List<DnsRecord> records) {
    this.object = object;
    this.id = id;
    this.name = name;
    this.status = status;
    this.region = region;
    this.sending = sending != null && sending;
    this.receiving = receiving != null && receiving;
    this.dnsProvider = dnsProvider;
    this.openTracking = openTracking != null && openTracking;
    this.clickTracking = clickTracking != null && clickTracking;
    this.tls = tls;
    this.trackingSubdomain = trackingSubdomain;
    this.returnPath = returnPath;
    this.ipPool = ipPool;
    this.dedicatedIpId = dedicatedIpId;
    this.createdAt = createdAt;
    this.lastCheckedAt = lastCheckedAt;
    this.verifiedAt = verifiedAt;
    this.records = Values.list(records);
  }

  /**
   * Always {@code "domain"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with dom_.
   *
   * @return the value
   */
  public String id() {
    return id;
  }

  /**
   * The name.
   *
   * @return the value
   */
  public String name() {
    return name;
  }

  /**
   * The status.
   *
   * @return the value
   */
  public DomainStatus status() {
    return status;
  }

  /**
   * The region.
   *
   * @return the value
   */
  public String region() {
    return region;
  }

  /**
   * The sending.
   *
   * @return the value
   */
  public boolean sending() {
    return sending;
  }

  /**
   * The receiving.
   *
   * @return the value
   */
  public boolean receiving() {
    return receiving;
  }

  /**
   * The DNS host, detected from the nameservers.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> dnsProvider() {
    return Optional.ofNullable(dnsProvider);
  }

  /**
   * The open tracking.
   *
   * @return the value
   */
  public boolean openTracking() {
    return openTracking;
  }

  /**
   * The click tracking.
   *
   * @return the value
   */
  public boolean clickTracking() {
    return clickTracking;
  }

  /**
   * The tls.
   *
   * @return the value
   */
  public TlsMode tls() {
    return tls;
  }

  /**
   * The tracking subdomain.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> trackingSubdomain() {
    return Optional.ofNullable(trackingSubdomain);
  }

  /**
   * The MAIL FROM domain, e.g. send.mail.acme.com.
   *
   * @return the value
   */
  public String returnPath() {
    return returnPath;
  }

  /**
   * The ip pool.
   *
   * @return the value
   */
  public IpPool ipPool() {
    return ipPool;
  }

  /**
   * The dedicated ip id.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> dedicatedIpId() {
    return Optional.ofNullable(dedicatedIpId);
  }

  /**
   * When it was created.
   *
   * @return the value
   */
  public Instant createdAt() {
    return createdAt;
  }

  /**
   * The last checked at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> lastCheckedAt() {
    return Optional.ofNullable(lastCheckedAt);
  }

  /**
   * The verified at.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Instant> verifiedAt() {
    return Optional.ofNullable(verifiedAt);
  }

  /**
   * The DNS records to publish. Left out of lists.
   *
   * @return the items, never null
   */
  public List<DnsRecord> records() {
    return records;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Domain that = (Domain) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(status, that.status)
        && Objects.equals(region, that.region)
        && sending == that.sending
        && receiving == that.receiving
        && Objects.equals(dnsProvider, that.dnsProvider)
        && openTracking == that.openTracking
        && clickTracking == that.clickTracking
        && Objects.equals(tls, that.tls)
        && Objects.equals(trackingSubdomain, that.trackingSubdomain)
        && Objects.equals(returnPath, that.returnPath)
        && Objects.equals(ipPool, that.ipPool)
        && Objects.equals(dedicatedIpId, that.dedicatedIpId)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(lastCheckedAt, that.lastCheckedAt)
        && Objects.equals(verifiedAt, that.verifiedAt)
        && Objects.equals(records, that.records);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        object,
        id,
        name,
        status,
        region,
        sending,
        receiving,
        dnsProvider,
        openTracking,
        clickTracking,
        tls,
        trackingSubdomain,
        returnPath,
        ipPool,
        dedicatedIpId,
        createdAt,
        lastCheckedAt,
        verifiedAt,
        records);
  }

  @Override
  public String toString() {
    return "Domain{object="
        + object
        + ", id="
        + id
        + ", name="
        + name
        + ", status="
        + status
        + ", region="
        + region
        + ", sending="
        + sending
        + ", receiving="
        + receiving
        + ", dnsProvider="
        + dnsProvider
        + ", openTracking="
        + openTracking
        + ", clickTracking="
        + clickTracking
        + ", tls="
        + tls
        + ", trackingSubdomain="
        + trackingSubdomain
        + ", returnPath="
        + returnPath
        + ", ipPool="
        + ipPool
        + ", dedicatedIpId="
        + dedicatedIpId
        + ", createdAt="
        + createdAt
        + ", lastCheckedAt="
        + lastCheckedAt
        + ", verifiedAt="
        + verifiedAt
        + ", records="
        + records
        + "}";
  }
}
