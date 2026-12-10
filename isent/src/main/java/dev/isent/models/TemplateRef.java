package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The template an email is rendered from, by id or alias (its published version), with values for
 * its variables. Variable keys are sent exactly as given.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class TemplateRef {
  @JsonProperty("id")
  private final String id;

  @JsonProperty("variables")
  private final Map<String, Object> variables;

  private TemplateRef(String id, Map<String, ?> variables) {
    this.id = Objects.requireNonNull(id, "id");
    this.variables =
        variables == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(variables));
  }

  /**
   * A template without variables.
   *
   * @param idOrAlias the template's id or alias
   * @return the reference
   */
  public static TemplateRef of(String idOrAlias) {
    return new TemplateRef(idOrAlias, null);
  }

  /**
   * A template with values for its variables (strings, numbers, booleans or null).
   *
   * @param idOrAlias the template's id or alias
   * @param variables the values, by variable key
   * @return the reference
   */
  public static TemplateRef of(String idOrAlias, Map<String, ?> variables) {
    return new TemplateRef(idOrAlias, Objects.requireNonNull(variables, "variables"));
  }

  /**
   * The template's id or alias.
   *
   * @return the id or alias
   */
  public String id() {
    return id;
  }

  /**
   * The variable values.
   *
   * @return the values, empty when none were given
   */
  public Map<String, Object> variables() {
    return variables == null ? Collections.emptyMap() : variables;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TemplateRef)) {
      return false;
    }
    TemplateRef that = (TemplateRef) o;
    return id.equals(that.id) && Objects.equals(variables, that.variables);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, variables);
  }

  @Override
  public String toString() {
    return "TemplateRef{id=" + id + ", variables=" + variables + "}";
  }
}
