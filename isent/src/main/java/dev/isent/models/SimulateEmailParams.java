package dev.isent.models;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Parameters for {@code emails().simulate}. Supply text, HTML or both. */
public final class SimulateEmailParams extends WireParams {
  private SimulateEmailParams(Builder builder) {
    super(builder.fields);
  }

  public static Builder builder() {
    return new Builder(new LinkedHashMap<>());
  }

  public Builder toBuilder() {
    return new Builder(copyFields());
  }

  /** Builds {@link SimulateEmailParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    public Builder event(SandboxEventType event) {
      return set("event", event);
    }

    public Builder from(String from) {
      return set("from", from);
    }

    public Builder to(String to) {
      return setList("to", to == null ? null : Collections.singletonList(to));
    }

    public Builder to(Collection<String> to) {
      return setList("to", to);
    }

    public Builder subject(String subject) {
      return set("subject", subject);
    }

    public Builder html(String html) {
      return set("html", html);
    }

    public Builder text(String text) {
      return set("text", text);
    }

    public Builder variables(Map<String, String> variables) {
      return setMap("variables", variables);
    }

    public SimulateEmailParams build() {
      require("event", "from", "to", "subject");
      if (!fields.containsKey("html") && !fields.containsKey("text")) {
        throw new IllegalStateException("html or text is required");
      }
      return new SimulateEmailParams(this);
    }
  }
}
