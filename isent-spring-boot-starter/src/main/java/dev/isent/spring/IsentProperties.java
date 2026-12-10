package dev.isent.spring;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The {@code isent.*} properties.
 *
 * <pre>
 * isent.api-key=${ISENT_API_KEY}
 * isent.timeout=10s
 * isent.webhook.signing-secret=${ISENT_WEBHOOK_SECRET}
 * </pre>
 */
@ConfigurationProperties(prefix = "isent")
public class IsentProperties {
  /** The API key, is_live_... or is_test_.... Default: the ISENT_API_KEY environment variable. */
  private String apiKey;

  /** The API's address. Default: ISENT_BASE_URL, else https://api.isent.dev/v1. */
  private String baseUrl;

  /** The timeout per attempt. Default: 30 seconds. */
  private Duration timeout;

  /** Retries after the first attempt, for GETs and the idempotent sends. Default: 2. */
  private Integer maxRetries;

  /** Headers sent with every request. */
  private Map<String, String> headers = new LinkedHashMap<>();

  /** Webhook verification. */
  private final Webhook webhook = new Webhook();

  /**
   * The API key.
   *
   * @return the key, or null for the environment variable
   */
  public String getApiKey() {
    return apiKey;
  }

  /**
   * Sets the API key.
   *
   * @param apiKey the key
   */
  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  /**
   * The API's address.
   *
   * @return the address, or null for the default
   */
  public String getBaseUrl() {
    return baseUrl;
  }

  /**
   * Sets the API's address.
   *
   * @param baseUrl the address
   */
  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  /**
   * The timeout per attempt.
   *
   * @return the timeout, or null for the default
   */
  public Duration getTimeout() {
    return timeout;
  }

  /**
   * Sets the timeout per attempt.
   *
   * @param timeout the timeout
   */
  public void setTimeout(Duration timeout) {
    this.timeout = timeout;
  }

  /**
   * Retries after the first attempt.
   *
   * @return the retries, or null for the default
   */
  public Integer getMaxRetries() {
    return maxRetries;
  }

  /**
   * Sets the retries after the first attempt.
   *
   * @param maxRetries the retries
   */
  public void setMaxRetries(Integer maxRetries) {
    this.maxRetries = maxRetries;
  }

  /**
   * Headers sent with every request.
   *
   * @return the headers
   */
  public Map<String, String> getHeaders() {
    return headers;
  }

  /**
   * Sets the headers sent with every request.
   *
   * @param headers the headers
   */
  public void setHeaders(Map<String, String> headers) {
    this.headers = headers == null ? new LinkedHashMap<>() : headers;
  }

  /**
   * Webhook verification.
   *
   * @return the webhook properties
   */
  public Webhook getWebhook() {
    return webhook;
  }

  @Override
  public String toString() {
    return "IsentProperties{baseUrl="
        + baseUrl
        + ", timeout="
        + timeout
        + ", maxRetries="
        + maxRetries
        + "}";
  }

  /** The {@code isent.webhook.*} properties. */
  public static class Webhook {
    /** The endpoint's signing secret, whsec_.... Set it to get a WebhookVerifier bean. */
    private String signingSecret;

    /** How far a webhook's timestamp may be from now. Default: 5 minutes. */
    private Duration tolerance;

    /**
     * The signing secret.
     *
     * @return the secret, or null
     */
    public String getSigningSecret() {
      return signingSecret;
    }

    /**
     * Sets the signing secret.
     *
     * @param signingSecret the secret
     */
    public void setSigningSecret(String signingSecret) {
      this.signingSecret = signingSecret;
    }

    /**
     * The tolerance.
     *
     * @return the tolerance, or null for the default
     */
    public Duration getTolerance() {
      return tolerance;
    }

    /**
     * Sets the tolerance.
     *
     * @param tolerance the tolerance
     */
    public void setTolerance(Duration tolerance) {
      this.tolerance = tolerance;
    }

    @Override
    public String toString() {
      return "Webhook{tolerance=" + tolerance + "}";
    }
  }
}
