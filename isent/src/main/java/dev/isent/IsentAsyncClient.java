package dev.isent;

/**
 * The asynchronous isent client: the same operations as {@link IsentClient}, each returning a
 * {@link java.util.concurrent.CompletableFuture} that fails with an {@link IsentException}. Get it
 * from {@link IsentClient#async()}; both share one configuration and connection pool.
 *
 * <pre>{@code
 * client.async().emails().send(params).thenAccept(sent -> log.info("sent {}", sent.id()));
 * }</pre>
 *
 * <p>Cancelling a future stops the call: its retries, waits and attachment downloads.
 */
public final class IsentAsyncClient {
  private final EmailServiceAsync emails;
  private final ReceivedEmailServiceAsync receivedEmails;
  private final DomainServiceAsync domains;
  private final ApiKeyServiceAsync apiKeys;
  private final ContactServiceAsync contacts;
  private final SegmentServiceAsync segments;
  private final TopicServiceAsync topics;
  private final BroadcastServiceAsync broadcasts;
  private final TemplateServiceAsync templates;
  private final EventServiceAsync events;
  private final WebhookServiceAsync webhooks;
  private final SuppressionServiceAsync suppressions;

  IsentAsyncClient(HttpCore core) {
    this.emails = new EmailServiceAsync(core);
    this.receivedEmails = new ReceivedEmailServiceAsync(core);
    this.domains = new DomainServiceAsync(core);
    this.apiKeys = new ApiKeyServiceAsync(core);
    this.contacts = new ContactServiceAsync(core);
    this.segments = new SegmentServiceAsync(core);
    this.topics = new TopicServiceAsync(core);
    this.broadcasts = new BroadcastServiceAsync(core);
    this.templates = new TemplateServiceAsync(core);
    this.events = new EventServiceAsync(core);
    this.webhooks = new WebhookServiceAsync(core);
    this.suppressions = new SuppressionServiceAsync(core);
  }

  /**
   * Send, schedule, retrieve and cancel email.
   *
   * @return the service
   */
  public EmailServiceAsync emails() {
    return emails;
  }

  /** Incoming messages and their attachments. */
  public ReceivedEmailServiceAsync receivedEmails() {
    return receivedEmails;
  }

  /**
   * Sending domains and their DNS records.
   *
   * @return the service
   */
  public DomainServiceAsync domains() {
    return domains;
  }

  /**
   * Keys for the API and SMTP.
   *
   * @return the service
   */
  public ApiKeyServiceAsync apiKeys() {
    return apiKeys;
  }

  /**
   * Your audience, and their topic subscriptions.
   *
   * @return the service
   */
  public ContactServiceAsync contacts() {
    return contacts;
  }

  /**
   * Groups of contacts to send broadcasts to.
   *
   * @return the service
   */
  public SegmentServiceAsync segments() {
    return segments;
  }

  /**
   * Subscription preferences.
   *
   * @return the service
   */
  public TopicServiceAsync topics() {
    return topics;
  }

  /**
   * Marketing email to a segment.
   *
   * @return the service
   */
  public BroadcastServiceAsync broadcasts() {
    return broadcasts;
  }

  /**
   * Reusable content with variables.
   *
   * @return the service
   */
  public TemplateServiceAsync templates() {
    return templates;
  }

  /**
   * Start automations from your app.
   *
   * @return the service
   */
  public EventServiceAsync events() {
    return events;
  }

  /**
   * Webhook endpoints, their deliveries, and request verification.
   *
   * @return the service
   */
  public WebhookServiceAsync webhooks() {
    return webhooks;
  }

  /**
   * Addresses isent will not send to.
   *
   * @return the service
   */
  public SuppressionServiceAsync suppressions() {
    return suppressions;
  }
}
