package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import java.util.Optional;

/** A DNS record to publish for a domain. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class DnsRecord {
  @JsonProperty("record")
  private final DnsRecordPurpose record;

  @JsonProperty("type")
  private final DnsRecordType type;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("value")
  private final String value;

  @JsonProperty("priority")
  private final Long priority;

  @JsonProperty("ttl")
  private final String ttl;

  @JsonProperty("status")
  private final DomainStatus status;

  @JsonProperty("required")
  private final boolean required;

  @JsonCreator
  DnsRecord(
      @JsonProperty("record") DnsRecordPurpose record,
      @JsonProperty("type") DnsRecordType type,
      @JsonProperty("name") String name,
      @JsonProperty("value") String value,
      @JsonProperty("priority") Long priority,
      @JsonProperty("ttl") String ttl,
      @JsonProperty("status") DomainStatus status,
      @JsonProperty("required") Boolean required) {
    this.record = record;
    this.type = type;
    this.name = name;
    this.value = value;
    this.priority = priority;
    this.ttl = ttl;
    this.status = status;
    this.required = required != null && required;
  }

  /**
   * The record.
   *
   * @return the value
   */
  public DnsRecordPurpose record() {
    return record;
  }

  /**
   * The type.
   *
   * @return the value
   */
  public DnsRecordType type() {
    return type;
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
   * The value.
   *
   * @return the value
   */
  public String value() {
    return value;
  }

  /**
   * The priority.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Long> priority() {
    return Optional.ofNullable(priority);
  }

  /**
   * The ttl.
   *
   * @return the value
   */
  public String ttl() {
    return ttl;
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
   * The required.
   *
   * @return the value
   */
  public boolean required() {
    return required;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DnsRecord that = (DnsRecord) o;
    return Objects.equals(record, that.record)
        && Objects.equals(type, that.type)
        && Objects.equals(name, that.name)
        && Objects.equals(value, that.value)
        && Objects.equals(priority, that.priority)
        && Objects.equals(ttl, that.ttl)
        && Objects.equals(status, that.status)
        && required == that.required;
  }

  @Override
  public int hashCode() {
    return Objects.hash(record, type, name, value, priority, ttl, status, required);
  }

  @Override
  public String toString() {
    return "DnsRecord{record="
        + record
        + ", type="
        + type
        + ", name="
        + name
        + ", value="
        + value
        + ", priority="
        + priority
        + ", ttl="
        + ttl
        + ", status="
        + status
        + ", required="
        + required
        + "}";
  }
}
