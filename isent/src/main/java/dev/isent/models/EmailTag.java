package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/** A name and value attached to an email, returned in its events and webhooks. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailTag {
  @JsonProperty("name")
  private final String name;

  @JsonProperty("value")
  private final String value;

  @JsonCreator
  EmailTag(@JsonProperty("name") String name, @JsonProperty("value") String value) {
    this.name = name;
    this.value = value;
  }

  /**
   * A tag.
   *
   * @param name the name
   * @param value the value
   * @return the tag
   */
  public static EmailTag of(String name, String value) {
    return new EmailTag(
        Objects.requireNonNull(name, "name"), Objects.requireNonNull(value, "value"));
  }

  /**
   * The name.
   *
   * @return the name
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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof EmailTag)) {
      return false;
    }
    EmailTag that = (EmailTag) o;
    return Objects.equals(name, that.name) && Objects.equals(value, that.value);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, value);
  }

  @Override
  public String toString() {
    return "EmailTag{name=" + name + ", value=" + value + "}";
  }
}
