package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.Instant;

/**
 * A webhook event, {@code { type, created_at, data }}, as {@link WebhookVerifier#verify} returns
 * it. Each event type is a subclass with a typed {@code data()}: check it with {@code instanceof}
 * (or a {@code switch} on {@link #type()}). An event type this version of the SDK does not know
 * arrives as {@link UnknownWebhookEvent}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "type",
    visible = true,
    defaultImpl = UnknownWebhookEvent.class)
@JsonSubTypes({
  @JsonSubTypes.Type(value = EmailSentEvent.class, name = WebhookEventTypes.EMAIL_SENT),
  @JsonSubTypes.Type(value = EmailDeliveredEvent.class, name = WebhookEventTypes.EMAIL_DELIVERED),
  @JsonSubTypes.Type(
      value = EmailDeliveryDelayedEvent.class,
      name = WebhookEventTypes.EMAIL_DELIVERY_DELAYED),
  @JsonSubTypes.Type(value = EmailBouncedEvent.class, name = WebhookEventTypes.EMAIL_BOUNCED),
  @JsonSubTypes.Type(value = EmailComplainedEvent.class, name = WebhookEventTypes.EMAIL_COMPLAINED),
  @JsonSubTypes.Type(value = EmailOpenedEvent.class, name = WebhookEventTypes.EMAIL_OPENED),
  @JsonSubTypes.Type(value = EmailClickedEvent.class, name = WebhookEventTypes.EMAIL_CLICKED),
  @JsonSubTypes.Type(value = EmailSuppressedEvent.class, name = WebhookEventTypes.EMAIL_SUPPRESSED),
  @JsonSubTypes.Type(value = EmailReceivedEvent.class, name = WebhookEventTypes.EMAIL_RECEIVED),
  @JsonSubTypes.Type(value = EmailScheduledEvent.class, name = WebhookEventTypes.EMAIL_SCHEDULED),
  @JsonSubTypes.Type(value = EmailFailedEvent.class, name = WebhookEventTypes.EMAIL_FAILED),
  @JsonSubTypes.Type(value = DomainCreatedEvent.class, name = WebhookEventTypes.DOMAIN_CREATED),
  @JsonSubTypes.Type(value = DomainUpdatedEvent.class, name = WebhookEventTypes.DOMAIN_UPDATED),
  @JsonSubTypes.Type(value = DomainDeletedEvent.class, name = WebhookEventTypes.DOMAIN_DELETED),
  @JsonSubTypes.Type(value = ContactCreatedEvent.class, name = WebhookEventTypes.CONTACT_CREATED),
  @JsonSubTypes.Type(value = ContactUpdatedEvent.class, name = WebhookEventTypes.CONTACT_UPDATED),
  @JsonSubTypes.Type(value = ContactDeletedEvent.class, name = WebhookEventTypes.CONTACT_DELETED)
})
public abstract class WebhookEvent {
  @JsonProperty("type")
  private final String type;

  @JsonProperty("created_at")
  private final Instant createdAt;

  WebhookEvent(String type, Instant createdAt) {
    this.type = type;
    this.createdAt = createdAt;
  }

  /**
   * The event type, such as {@code email.delivered} (see {@link WebhookEventTypes}).
   *
   * @return the type
   */
  public final String type() {
    return type;
  }

  /**
   * When the event happened.
   *
   * @return the time
   */
  public final Instant createdAt() {
    return createdAt;
  }
}
