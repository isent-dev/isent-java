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

/** Reusable email content with variables. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Template extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("id")
  private final String id;

  @JsonProperty("name")
  private final String name;

  @JsonProperty("alias")
  private final String alias;

  @JsonProperty("subject")
  private final String subject;

  @JsonProperty("preview_text")
  private final String previewText;

  @JsonProperty("editor")
  private final TemplateEditor editor;

  @JsonProperty("from")
  private final String from;

  @JsonProperty("reply_to")
  private final String replyTo;

  @JsonProperty("html")
  private final String html;

  @JsonProperty("text")
  private final String text;

  @JsonProperty("variables")
  private final List<TemplateVariable> variables;

  @JsonProperty("status")
  private final TemplateStatus status;

  @JsonProperty("published_version")
  private final Long publishedVersion;

  @JsonProperty("created_at")
  private final Instant createdAt;

  @JsonProperty("updated_at")
  private final Instant updatedAt;

  @JsonCreator
  Template(
      @JsonProperty("object") String object,
      @JsonProperty("id") String id,
      @JsonProperty("name") String name,
      @JsonProperty("alias") String alias,
      @JsonProperty("subject") String subject,
      @JsonProperty("preview_text") String previewText,
      @JsonProperty("editor") TemplateEditor editor,
      @JsonProperty("from") String from,
      @JsonProperty("reply_to") String replyTo,
      @JsonProperty("html") String html,
      @JsonProperty("text") String text,
      @JsonProperty("variables") List<TemplateVariable> variables,
      @JsonProperty("status") TemplateStatus status,
      @JsonProperty("published_version") Long publishedVersion,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("updated_at") Instant updatedAt) {
    this.object = object;
    this.id = id;
    this.name = name;
    this.alias = alias;
    this.subject = subject;
    this.previewText = previewText;
    this.editor = editor;
    this.from = from;
    this.replyTo = replyTo;
    this.html = html;
    this.text = text;
    this.variables = Values.list(variables);
    this.status = status;
    this.publishedVersion = publishedVersion;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  /**
   * Always {@code "template"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * Unique id, starts with tmpl_.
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
   * The alias.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> alias() {
    return Optional.ofNullable(alias);
  }

  /**
   * The subject.
   *
   * @return the value
   */
  public String subject() {
    return subject;
  }

  /**
   * The preheader inbox lists show after the subject. Sends add it to the top of the html, hidden.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> previewText() {
    return Optional.ofNullable(previewText);
  }

  /**
   * How the template is edited: {@code VISUAL}, built in the dashboard's visual editor, which
   * renders html and text; {@code HTML}, html written by hand. Setting html through the API makes a
   * template html.
   *
   * @return the value
   */
  public TemplateEditor editor() {
    return editor;
  }

  /**
   * The from.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> from() {
    return Optional.ofNullable(from);
  }

  /**
   * The reply to.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> replyTo() {
    return Optional.ofNullable(replyTo);
  }

  /**
   * The html.
   *
   * @return the value
   */
  public String html() {
    return html;
  }

  /**
   * The text.
   *
   * @return the value, or empty when there is none
   */
  public Optional<String> text() {
    return Optional.ofNullable(text);
  }

  /**
   * The variables.
   *
   * @return the items, never null
   */
  public List<TemplateVariable> variables() {
    return variables;
  }

  /**
   * The status.
   *
   * @return the value
   */
  public TemplateStatus status() {
    return status;
  }

  /**
   * The published version.
   *
   * @return the value, or empty when there is none
   */
  public Optional<Long> publishedVersion() {
    return Optional.ofNullable(publishedVersion);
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
   * When it last changed.
   *
   * @return the value
   */
  public Instant updatedAt() {
    return updatedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Template that = (Template) o;
    return Objects.equals(object, that.object)
        && Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(alias, that.alias)
        && Objects.equals(subject, that.subject)
        && Objects.equals(previewText, that.previewText)
        && Objects.equals(editor, that.editor)
        && Objects.equals(from, that.from)
        && Objects.equals(replyTo, that.replyTo)
        && Objects.equals(html, that.html)
        && Objects.equals(text, that.text)
        && Objects.equals(variables, that.variables)
        && Objects.equals(status, that.status)
        && Objects.equals(publishedVersion, that.publishedVersion)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(updatedAt, that.updatedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        object,
        id,
        name,
        alias,
        subject,
        previewText,
        editor,
        from,
        replyTo,
        html,
        text,
        variables,
        status,
        publishedVersion,
        createdAt,
        updatedAt);
  }

  @Override
  public String toString() {
    return "Template{object="
        + object
        + ", id="
        + id
        + ", name="
        + name
        + ", alias="
        + alias
        + ", subject="
        + subject
        + ", previewText="
        + previewText
        + ", editor="
        + editor
        + ", from="
        + from
        + ", replyTo="
        + replyTo
        + ", html="
        + html
        + ", text="
        + text
        + ", variables="
        + variables
        + ", status="
        + status
        + ", publishedVersion="
        + publishedVersion
        + ", createdAt="
        + createdAt
        + ", updatedAt="
        + updatedAt
        + "}";
  }
}
