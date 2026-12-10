package dev.isent.models;

import dev.isent.Attachment;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One email to send, for {@code emails().send} and {@code emails().batch}. Required: {@code to};
 * set {@code html}, {@code text} or a {@code template}.
 *
 * <pre>{@code
 * SendEmailParams.builder()
 *     .from("Acme <hello@mail.acme.com>")
 *     .to("amira@example.com")
 *     .subject("Welcome to Acme")
 *     .html("<p>Welcome!</p>")
 *     .build();
 * }</pre>
 *
 * <p>Recipient fields are always sent as arrays; the one-address setters are a shorthand for a
 * one-element list. {@code headers} and the template's variables keep their keys as given.
 */
public final class SendEmailParams extends WireParams {
  private SendEmailParams(Builder builder) {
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

  /**
   * The attachments, as given (files and URLs are read when the email is sent).
   *
   * @return the attachments, never null
   */
  public List<Attachment> attachments() {
    Object value = field("attachments");
    if (!(value instanceof List)) {
      return Collections.emptyList();
    }
    @SuppressWarnings("unchecked")
    List<Attachment> attachments = (List<Attachment>) value;
    return attachments;
  }

  /** Builds {@link SendEmailParams}. */
  public static final class Builder extends WireParams.Builder<Builder> {
    private Builder(Map<String, Object> fields) {
      super(fields);
    }

    @Override
    Builder self() {
      return this;
    }

    /**
     * The sender, {@code "Name <address@your-domain>"}, on a verified domain. Optional with a
     * template that sets one.
     *
     * @param from the sender; null leaves it out
     * @return this builder
     */
    public Builder from(String from) {
      return set("from", from);
    }

    /**
     * One recipient.
     *
     * @param to the address; null leaves it out
     * @return this builder
     */
    public Builder to(String to) {
      return setList("to", to == null ? null : Collections.singletonList(to));
    }

    /**
     * Up to 50 recipients.
     *
     * @param to the addresses; null leaves it out
     * @return this builder
     */
    public Builder to(Collection<String> to) {
      return setList("to", to);
    }

    /**
     * One Cc recipient.
     *
     * @param cc the address; null leaves it out
     * @return this builder
     */
    public Builder cc(String cc) {
      return setList("cc", cc == null ? null : Collections.singletonList(cc));
    }

    /**
     * Up to 50 Cc recipients.
     *
     * @param cc the addresses; null leaves it out
     * @return this builder
     */
    public Builder cc(Collection<String> cc) {
      return setList("cc", cc);
    }

    /**
     * One Bcc recipient.
     *
     * @param bcc the address; null leaves it out
     * @return this builder
     */
    public Builder bcc(String bcc) {
      return setList("bcc", bcc == null ? null : Collections.singletonList(bcc));
    }

    /**
     * Up to 50 Bcc recipients.
     *
     * @param bcc the addresses; null leaves it out
     * @return this builder
     */
    public Builder bcc(Collection<String> bcc) {
      return setList("bcc", bcc);
    }

    /**
     * One Reply-To address.
     *
     * @param replyTo the address; null leaves it out
     * @return this builder
     */
    public Builder replyTo(String replyTo) {
      return setList("reply_to", replyTo == null ? null : Collections.singletonList(replyTo));
    }

    /**
     * Up to 50 Reply-To addresses.
     *
     * @param replyTo the addresses; null leaves it out
     * @return this builder
     */
    public Builder replyTo(Collection<String> replyTo) {
      return setList("reply_to", replyTo);
    }

    /**
     * The subject (up to 998 characters). Optional with a template.
     *
     * @param subject the subject; null leaves it out
     * @return this builder
     */
    public Builder subject(String subject) {
      return set("subject", subject);
    }

    /**
     * The HTML body.
     *
     * @param html the HTML; null leaves it out
     * @return this builder
     */
    public Builder html(String html) {
      return set("html", html);
    }

    /**
     * The plain-text body.
     *
     * @param text the text; null leaves it out
     * @return this builder
     */
    public Builder text(String text) {
      return set("text", text);
    }

    /**
     * Tags (up to 50), returned in events and webhooks.
     *
     * @param tags the tags; null leaves them out
     * @return this builder
     */
    public Builder tags(List<EmailTag> tags) {
      return setList("tags", tags);
    }

    /**
     * Adds a tag.
     *
     * @param name the name
     * @param value the value
     * @return this builder
     */
    public Builder tag(String name, String value) {
      return add("tags", EmailTag.of(name, value));
    }

    /**
     * Custom email headers, names kept as given.
     *
     * @param headers the headers; null leaves them out
     * @return this builder
     */
    public Builder headers(Map<String, String> headers) {
      return setMap("headers", headers);
    }

    /**
     * Adds a custom email header, its name kept as given.
     *
     * @param name the header name
     * @param value the value
     * @return this builder
     */
    public Builder header(String name, String value) {
      return put("headers", name, value);
    }

    /**
     * The attachments.
     *
     * @param attachments the attachments; null leaves them out
     * @return this builder
     */
    public Builder attachments(List<Attachment> attachments) {
      return setList("attachments", attachments);
    }

    /**
     * Adds an attachment.
     *
     * @param attachment the attachment
     * @return this builder
     */
    public Builder attachment(Attachment attachment) {
      return add("attachments", attachment);
    }

    /**
     * When to send: ISO 8601, or natural language such as {@code "in 1 hour"}, up to 30 days ahead.
     *
     * @param scheduledAt the time; null sends now
     * @return this builder
     */
    public Builder scheduledAt(String scheduledAt) {
      return set("scheduled_at", scheduledAt);
    }

    /**
     * When to send, up to 30 days ahead.
     *
     * @param scheduledAt the time; null sends now
     * @return this builder
     */
    public Builder scheduledAt(Instant scheduledAt) {
      return set("scheduled_at", scheduledAt == null ? null : scheduledAt.toString());
    }

    /**
     * Render the email from a template (its published version).
     *
     * @param template the template and its variables; null leaves it out
     * @return this builder
     */
    public Builder template(TemplateRef template) {
      return set("template", template);
    }

    /**
     * The parameters.
     *
     * @return the parameters
     * @throws IllegalStateException when {@code to} is missing
     */
    public SendEmailParams build() {
      require("to");
      return new SendEmailParams(this);
    }
  }
}
