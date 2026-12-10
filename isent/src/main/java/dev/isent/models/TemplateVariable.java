package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;
import java.util.Optional;

/** A variable of a template, such as {@code first_name}, with an optional fallback. */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class TemplateVariable {
  @JsonProperty("key")
  private final String key;

  @JsonProperty("type")
  private final TemplateVariableType type;

  @JsonProperty("fallback")
  private final String fallback;

  @JsonProperty("required")
  private final Boolean required;

  @JsonCreator
  TemplateVariable(
      @JsonProperty("key") String key,
      @JsonProperty("type") TemplateVariableType type,
      @JsonProperty("fallback") String fallback,
      @JsonProperty("required") Boolean required) {
    this.key = key;
    this.type = type;
    this.fallback = fallback;
    this.required = required;
  }

  /**
   * A variable without a fallback.
   *
   * @param key the key, as used in the content ({@code {{first_name}}})
   * @param type its type: {@code STRING}, {@code NUMBER}, {@code URL} or {@code DATE}
   * @return the variable
   */
  public static TemplateVariable of(String key, TemplateVariableType type) {
    return new TemplateVariable(
        Objects.requireNonNull(key, "key"), Objects.requireNonNull(type, "type"), null, null);
  }

  /**
   * A variable with a fallback, used when an email does not set it.
   *
   * @param key the key
   * @param type its type
   * @param fallback the fallback value
   * @return the variable
   */
  public static TemplateVariable of(String key, TemplateVariableType type, String fallback) {
    return new TemplateVariable(
        Objects.requireNonNull(key, "key"), Objects.requireNonNull(type, "type"), fallback, null);
  }

  /**
   * This variable, required or optional. {@code true}: a send fails unless it passes this variable
   * (the fallback is not used). {@code false}: optional, empty when neither a value nor a fallback
   * is given. Not set (the default): the fallback, else the send fails.
   *
   * @param required whether sends must pass it
   * @return a copy with {@code required} set
   */
  public TemplateVariable withRequired(boolean required) {
    return new TemplateVariable(key, type, fallback, required);
  }

  /**
   * The key.
   *
   * @return the key
   */
  public String key() {
    return key;
  }

  /**
   * The type.
   *
   * @return the type
   */
  public TemplateVariableType type() {
    return type;
  }

  /**
   * The fallback value.
   *
   * @return the fallback, or empty
   */
  public Optional<String> fallback() {
    return Optional.ofNullable(fallback);
  }

  /**
   * Whether sends must pass this variable: {@code true}, a send fails unless it passes it (the
   * fallback is not used); {@code false}, optional, empty when neither a value nor a fallback is
   * given; empty, the fallback, else the send fails.
   *
   * @return the value, or empty when it is not set
   */
  public Optional<Boolean> required() {
    return Optional.ofNullable(required);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TemplateVariable)) {
      return false;
    }
    TemplateVariable that = (TemplateVariable) o;
    return Objects.equals(key, that.key)
        && type == that.type
        && Objects.equals(fallback, that.fallback)
        && Objects.equals(required, that.required);
  }

  @Override
  public int hashCode() {
    return Objects.hash(key, type, fallback, required);
  }

  @Override
  public String toString() {
    return "TemplateVariable{key="
        + key
        + ", type="
        + type
        + ", fallback="
        + fallback
        + ", required="
        + required
        + "}";
  }
}
