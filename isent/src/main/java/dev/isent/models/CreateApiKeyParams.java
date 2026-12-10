package dev.isent.models;

import java.util.LinkedHashMap;
import java.util.Map;

/** An API key to create. For {@code apiKeys().create}. Required: {@code name}. */
public final class CreateApiKeyParams extends WireParams {
  private CreateApiKeyParams(Builder builder) {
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

  /** Builds {@link CreateApiKeyParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * A name to recognise the key by.
     *
     * @param name the value; null leaves it out
     * @return this builder
     */
    public Builder name(String name) {
      return set("name", name);
    }

    /**
     * What the key may do (default full access).
     *
     * @param permission the value; null leaves it out
     * @return this builder
     */
    public Builder permission(ApiKeyPermission permission) {
      return set("permission", permission);
    }

    /**
     * Limit a sending-access key to one domain.
     *
     * @param domainId the value; null leaves it out
     * @return this builder
     */
    public Builder domainId(String domainId) {
      return set("domain_id", domainId);
    }

    /**
     * A live or a test key.
     *
     * @param mode the value; null leaves it out
     * @return this builder
     */
    public Builder mode(ApiKeyMode mode) {
      return set("mode", mode);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     */
    public CreateApiKeyParams build() {
      require("name");
      return new CreateApiKeyParams(this);
    }
  }
}
