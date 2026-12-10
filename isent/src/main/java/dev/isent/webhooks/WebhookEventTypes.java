package dev.isent.webhooks;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The webhook event types, for {@code webhooks().create(...)} and for matching {@link
 * WebhookEvent#type()}.
 */
public final class WebhookEventTypes {
  /** {@code email.sent}: handed to the recipient's mail server. */
  public static final String EMAIL_SENT = "email.sent";

  /** {@code email.delivered}: accepted by the recipient's mail server. */
  public static final String EMAIL_DELIVERED = "email.delivered";

  /**
   * {@code email.delivery_delayed}: delivery is taking longer; the email is still being retried
   * (soft bounces too).
   */
  public static final String EMAIL_DELIVERY_DELAYED = "email.delivery_delayed";

  /** {@code email.bounced}: permanently rejected; the address is suppressed. */
  public static final String EMAIL_BOUNCED = "email.bounced";

  /** {@code email.complained}: marked as spam; the address is suppressed. */
  public static final String EMAIL_COMPLAINED = "email.complained";

  /** {@code email.opened}: opened (open tracking on). */
  public static final String EMAIL_OPENED = "email.opened";

  /** {@code email.clicked}: a link was clicked (click tracking on). */
  public static final String EMAIL_CLICKED = "email.clicked";

  /** {@code email.suppressed}: recipients were skipped because they are suppressed. */
  public static final String EMAIL_SUPPRESSED = "email.suppressed";

  /** {@code email.received}: an inbound email was received and parsed. */
  public static final String EMAIL_RECEIVED = "email.received";

  /** {@code email.scheduled}: accepted for sending later. */
  public static final String EMAIL_SCHEDULED = "email.scheduled";

  /** {@code email.failed}: could not be sent. */
  public static final String EMAIL_FAILED = "email.failed";

  /** {@code domain.created}: a domain was added. */
  public static final String DOMAIN_CREATED = "domain.created";

  /** {@code domain.updated}: a domain changed: its status after a check, or its settings. */
  public static final String DOMAIN_UPDATED = "domain.updated";

  /** {@code domain.deleted}: a domain was deleted. */
  public static final String DOMAIN_DELETED = "domain.deleted";

  /** {@code contact.created}: a contact was created. */
  public static final String CONTACT_CREATED = "contact.created";

  /** {@code contact.updated}: a contact changed, unsubscribed or changed topics. */
  public static final String CONTACT_UPDATED = "contact.updated";

  /** {@code contact.deleted}: a contact was deleted. */
  public static final String CONTACT_DELETED = "contact.deleted";

  /** Every event type. */
  public static final List<String> ALL =
      Collections.unmodifiableList(
          Arrays.asList(
              EMAIL_SENT,
              EMAIL_DELIVERED,
              EMAIL_DELIVERY_DELAYED,
              EMAIL_BOUNCED,
              EMAIL_COMPLAINED,
              EMAIL_OPENED,
              EMAIL_CLICKED,
              EMAIL_SUPPRESSED,
              EMAIL_RECEIVED,
              EMAIL_SCHEDULED,
              EMAIL_FAILED,
              DOMAIN_CREATED,
              DOMAIN_UPDATED,
              DOMAIN_DELETED,
              CONTACT_CREATED,
              CONTACT_UPDATED,
              CONTACT_DELETED));

  private WebhookEventTypes() {}
}
