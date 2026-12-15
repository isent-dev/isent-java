package dev.isent;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;
import java.util.function.Function;

/**
 * The isent API client. Thread-safe: create one and share it.
 *
 * <pre>{@code
 * IsentClient client = IsentClient.builder().apiKey("is_live_...").build();
 * SendEmailResponse sent = client.emails().send(SendEmailParams.builder()
 *     .from("Acme <hello@mail.acme.com>")
 *     .to("amira@example.com")
 *     .subject("Welcome to Acme")
 *     .html("<p>Welcome!</p>")
 *     .build());
 * }</pre>
 *
 * <p>Calls block and throw an {@link IsentException}; {@link #async()} has the same operations
 * returning {@link java.util.concurrent.CompletableFuture}. GETs and the three idempotent sends
 * ({@code emails().send}, {@code emails().batch}, {@code events().send}, which get an
 * Idempotency-Key automatically) are retried on 429, 5xx (but 501), network errors and timeouts,
 * honouring {@code retry-after}.
 */
public final class IsentClient {
  /** This SDK's version, sent in the User-Agent ({@code isent-java/<version>}). */
  public static final String VERSION = "1.0.1"; // x-release-please-version

  /** The API's address. */
  public static final String DEFAULT_BASE_URL = "https://api.isent.dev/v1";

  /** The default timeout per attempt. */
  public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

  /** The default number of retries after the first attempt. */
  public static final int DEFAULT_MAX_RETRIES = 2;

  private final IsentAsyncClient async;
  private final EmailService emails;
  private final ReceivedEmailService receivedEmails;
  private final DomainService domains;
  private final ApiKeyService apiKeys;
  private final ContactService contacts;
  private final SegmentService segments;
  private final TopicService topics;
  private final BroadcastService broadcasts;
  private final TemplateService templates;
  private final EventService events;
  private final WebhookService webhooks;
  private final SuppressionService suppressions;

  private IsentClient(HttpCore core) {
    this.async = new IsentAsyncClient(core);
    this.emails = new EmailService(async.emails());
    this.receivedEmails = new ReceivedEmailService(async.receivedEmails());
    this.domains = new DomainService(async.domains());
    this.apiKeys = new ApiKeyService(async.apiKeys());
    this.contacts = new ContactService(async.contacts());
    this.segments = new SegmentService(async.segments());
    this.topics = new TopicService(async.topics());
    this.broadcasts = new BroadcastService(async.broadcasts());
    this.templates = new TemplateService(async.templates());
    this.events = new EventService(async.events());
    this.webhooks = new WebhookService(async.webhooks());
    this.suppressions = new SuppressionService(async.suppressions());
  }

  /**
   * A client configured from the environment: {@code ISENT_API_KEY} and, optionally, {@code
   * ISENT_BASE_URL}.
   *
   * @return the client
   * @throws IsentException {@code missing_api_key} when {@code ISENT_API_KEY} is not set
   */
  public static IsentClient create() {
    return builder().build();
  }

  /**
   * A builder.
   *
   * @return a new builder
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * The same operations, asynchronous.
   *
   * @return the asynchronous client
   */
  public IsentAsyncClient async() {
    return async;
  }

  /**
   * Send, schedule, retrieve and cancel email.
   *
   * @return the service
   */
  public EmailService emails() {
    return emails;
  }

  /** Incoming messages and their attachments. */
  public ReceivedEmailService receivedEmails() {
    return receivedEmails;
  }

  /**
   * Sending domains and their DNS records.
   *
   * @return the service
   */
  public DomainService domains() {
    return domains;
  }

  /**
   * Keys for the API and SMTP.
   *
   * @return the service
   */
  public ApiKeyService apiKeys() {
    return apiKeys;
  }

  /**
   * Your audience, and their topic subscriptions.
   *
   * @return the service
   */
  public ContactService contacts() {
    return contacts;
  }

  /**
   * Groups of contacts to send broadcasts to.
   *
   * @return the service
   */
  public SegmentService segments() {
    return segments;
  }

  /**
   * Subscription preferences.
   *
   * @return the service
   */
  public TopicService topics() {
    return topics;
  }

  /**
   * Marketing email to a segment.
   *
   * @return the service
   */
  public BroadcastService broadcasts() {
    return broadcasts;
  }

  /**
   * Reusable content with variables.
   *
   * @return the service
   */
  public TemplateService templates() {
    return templates;
  }

  /**
   * Start automations from your app.
   *
   * @return the service
   */
  public EventService events() {
    return events;
  }

  /**
   * Webhook endpoints, their deliveries, and request verification.
   *
   * @return the service
   */
  public WebhookService webhooks() {
    return webhooks;
  }

  /**
   * Addresses isent will not send to.
   *
   * @return the service
   */
  public SuppressionService suppressions() {
    return suppressions;
  }

  /** Builds an {@link IsentClient}. */
  public static final class Builder {
    private String apiKey;
    private String baseUrl;
    private Duration timeout = DEFAULT_TIMEOUT;
    private int maxRetries = DEFAULT_MAX_RETRIES;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private HttpClient httpClient;
    private Function<String, String> environment = System::getenv;
    private HttpCore.Delayer delayer = HttpCore.REAL_DELAY;
    private DoubleSupplier random = () -> ThreadLocalRandom.current().nextDouble();
    private Clock clock = Clock.systemUTC();

    private Builder() {}

    /**
     * The API key, {@code is_live_...} or {@code is_test_...}. Default: the {@code ISENT_API_KEY}
     * environment variable.
     *
     * @param apiKey the key
     * @return this builder
     */
    public Builder apiKey(String apiKey) {
      this.apiKey = apiKey;
      return this;
    }

    /**
     * The API's address. Default: {@code ISENT_BASE_URL}, else {@value
     * IsentClient#DEFAULT_BASE_URL}.
     *
     * @param baseUrl the address, such as {@code https://api.isent.dev/v1}
     * @return this builder
     */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
      return this;
    }

    /**
     * The timeout per attempt (default 30 seconds), for connecting and for the whole answer.
     *
     * @param timeout a positive duration
     * @return this builder
     */
    public Builder timeout(Duration timeout) {
      Objects.requireNonNull(timeout, "timeout");
      if (timeout.isZero() || timeout.isNegative()) {
        throw new IllegalArgumentException("timeout must be positive");
      }
      this.timeout = timeout;
      return this;
    }

    /**
     * Retries after the first attempt (default 2), for GETs and the idempotent sends only.
     *
     * @param maxRetries zero or more
     * @return this builder
     */
    public Builder maxRetries(int maxRetries) {
      if (maxRetries < 0) {
        throw new IllegalArgumentException("maxRetries must be zero or more");
      }
      this.maxRetries = maxRetries;
      return this;
    }

    /**
     * A header sent with every request. An {@code Idempotency-Key} set here is never sent, on any
     * operation: the idempotent sends always get a fresh key unless the call passes one, since a
     * fixed key would make every later send a replay, and no other operation takes one.
     *
     * @param name the header name
     * @param value the value
     * @return this builder
     */
    public Builder header(String name, String value) {
      headers.put(Objects.requireNonNull(name, "name"), Objects.requireNonNull(value, "value"));
      return this;
    }

    /**
     * Headers sent with every request (see {@link #header(String, String)}).
     *
     * @param headers the headers
     * @return this builder
     */
    public Builder headers(Map<String, String> headers) {
      headers.forEach(this::header);
      return this;
    }

    /**
     * The {@link HttpClient} to send with, for a proxy, an executor or TLS settings. Default: one
     * with the timeout as its connect timeout, HTTP/2 where the server offers it, and redirects not
     * followed. Yours must not follow redirects either ({@link HttpClient.Redirect#NEVER}, the
     * default of {@link HttpClient#newBuilder()}): a redirect would send the request, and your API
     * key, somewhere else. Attachment downloads follow theirs themselves.
     *
     * @param httpClient the client
     * @return this builder
     * @throws IllegalArgumentException when the client follows redirects
     */
    public Builder httpClient(HttpClient httpClient) {
      Objects.requireNonNull(httpClient, "httpClient");
      if (httpClient.followRedirects() != HttpClient.Redirect.NEVER) {
        throw new IllegalArgumentException(
            "The HttpClient follows redirects ("
                + httpClient.followRedirects()
                + "): API requests must never follow one. Build it with"
                + " followRedirects(HttpClient.Redirect.NEVER).");
      }
      this.httpClient = httpClient;
      return this;
    }

    Builder environment(Function<String, String> environment) {
      this.environment = environment;
      return this;
    }

    Builder delayer(HttpCore.Delayer delayer) {
      this.delayer = delayer;
      return this;
    }

    Builder random(DoubleSupplier random) {
      this.random = random;
      return this;
    }

    Builder clock(Clock clock) {
      this.clock = clock;
      return this;
    }

    /**
     * The client.
     *
     * @return the client
     * @throws IsentException {@code missing_api_key} when no key was given and {@code
     *     ISENT_API_KEY} is not set
     */
    public IsentClient build() {
      String key = blankToNull(apiKey);
      if (key == null) {
        key = HttpCore.env(environment, "ISENT_API_KEY").orElse(null);
      }
      if (key == null) {
        throw new IsentException(
            "missing_api_key",
            "Missing API key. Pass it to IsentClient.builder().apiKey(...) or set the ISENT_API_KEY"
                + " environment variable.");
      }
      String url = blankToNull(baseUrl);
      if (url == null) {
        url = HttpCore.env(environment, "ISENT_BASE_URL").orElse(DEFAULT_BASE_URL);
      }
      url = url.trim().replaceAll("/+$", "");
      HttpClient http =
          httpClient != null
              ? httpClient
              : HttpClient.newBuilder()
                  .connectTimeout(timeout)
                  .followRedirects(HttpClient.Redirect.NEVER)
                  .build();
      return new IsentClient(
          new HttpCore(key, url, timeout, maxRetries, headers, http, delayer, random, clock));
    }

    private static String blankToNull(String value) {
      return value == null || value.trim().isEmpty() ? null : value.trim();
    }
  }

  @Override
  public String toString() {
    return "IsentClient";
  }
}
