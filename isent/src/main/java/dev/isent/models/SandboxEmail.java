package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A rendered message and an unsigned webhook fixture. This message was never sent or stored. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SandboxEmail extends IsentObject {
  @JsonProperty("id")
  private final String id;

  @JsonProperty("preview")
  private final Preview preview;

  @JsonProperty("event")
  private final Event event;

  @JsonCreator
  SandboxEmail(
      @JsonProperty("id") String id,
      @JsonProperty("preview") Preview preview,
      @JsonProperty("event") Event event) {
    this.id = id;
    this.preview = preview;
    this.event = event;
  }

  /** Temporary message id. */
  public String id() {
    return id;
  }

  public Preview preview() {
    return preview;
  }

  public Event event() {
    return event;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SandboxEmail)) {
      return false;
    }
    SandboxEmail that = (SandboxEmail) o;
    return Objects.equals(id, that.id)
        && Objects.equals(preview, that.preview)
        && Objects.equals(event, that.event);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, preview, event);
  }

  @Override
  public String toString() {
    return "SandboxEmail{id=" + id + "}";
  }

  /** Rendered subject and message bodies. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Preview {
    @JsonProperty("subject")
    private final String subject;

    @JsonProperty("html")
    private final String html;

    @JsonProperty("text")
    private final String text;

    @JsonCreator
    Preview(
        @JsonProperty("subject") String subject,
        @JsonProperty("html") String html,
        @JsonProperty("text") String text) {
      this.subject = subject;
      this.html = html;
      this.text = text;
    }

    public String subject() {
      return subject;
    }

    public Optional<String> html() {
      return Optional.ofNullable(html);
    }

    public Optional<String> text() {
      return Optional.ofNullable(text);
    }

    @Override
    public boolean equals(Object o) {
      if (!(o instanceof Preview)) {
        return false;
      }
      Preview that = (Preview) o;
      return Objects.equals(subject, that.subject)
          && Objects.equals(html, that.html)
          && Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
      return Objects.hash(subject, html, text);
    }
  }

  /** An unsigned example payload. The data keys depend on the selected event. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Event {
    @JsonProperty("type")
    private final SandboxEventType type;

    @JsonProperty("created_at")
    private final Instant createdAt;

    @JsonProperty("data")
    private final Map<String, Object> data;

    @JsonCreator
    Event(
        @JsonProperty("type") SandboxEventType type,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("data") Map<String, Object> data) {
      this.type = type;
      this.createdAt = createdAt;
      this.data = Values.map(data);
    }

    public SandboxEventType type() {
      return type;
    }

    public Instant createdAt() {
      return createdAt;
    }

    public Map<String, Object> data() {
      return data;
    }

    @Override
    public boolean equals(Object o) {
      if (!(o instanceof Event)) {
        return false;
      }
      Event that = (Event) o;
      return type == that.type
          && Objects.equals(createdAt, that.createdAt)
          && Objects.equals(data, that.data);
    }

    @Override
    public int hashCode() {
      return Objects.hash(type, createdAt, data);
    }
  }
}
