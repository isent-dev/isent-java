package dev.isent.webhooks;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.models.EmailTag;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** {@code email.clicked}: a link was clicked (click tracking on). */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EmailClickedEvent extends WebhookEvent {
  @JsonProperty("data")
  private final Data data;

  @JsonCreator
  EmailClickedEvent(
      @JsonProperty("type") String type,
      @JsonProperty("created_at") Instant createdAt,
      @JsonProperty("data") Data data) {
    super(type, createdAt);
    this.data = data;
  }

  /**
   * The event's payload.
   *
   * @return the payload
   */
  public Data data() {
    return data;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EmailClickedEvent that = (EmailClickedEvent) o;
    return Objects.equals(type(), that.type())
        && Objects.equals(createdAt(), that.createdAt())
        && Objects.equals(data, that.data);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type(), createdAt(), data);
  }

  @Override
  public String toString() {
    return "EmailClickedEvent{type="
        + type()
        + ", createdAt="
        + createdAt()
        + ", data="
        + data
        + "}";
  }

  /** The payload of {@code email.clicked}. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Data extends EmailEventData {
    @JsonProperty("event")
    private final Click event;

    @JsonCreator
    Data(
        @JsonProperty("email_id") String emailId,
        @JsonProperty("from") String from,
        @JsonProperty("to") List<String> to,
        @JsonProperty("subject") String subject,
        @JsonProperty("tags") List<EmailTag> tags,
        @JsonProperty("broadcast_id") String broadcastId,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("event") Click event) {
      super(emailId, from, to, subject, tags, broadcastId, createdAt);
      this.event = event;
    }

    /**
     * The click.
     *
     * @return the value
     */
    public Click event() {
      return event;
    }

    @Override
    public boolean equals(Object o) {
      if (!super.equals(o)) {
        return false;
      }
      Data that = (Data) o;
      return Objects.equals(event, that.event);
    }

    @Override
    public int hashCode() {
      return Objects.hash(super.hashCode(), event);
    }

    @Override
    public String toString() {
      return "Data{emailId="
          + emailId()
          + ", from="
          + from()
          + ", to="
          + to()
          + ", subject="
          + subject()
          + ", tags="
          + tags()
          + ", broadcastId="
          + broadcastId().orElse(null)
          + ", createdAt="
          + createdAt()
          + ", event="
          + event
          + "}";
    }
  }

  /** The click. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static final class Click {
    @JsonProperty("link")
    private final String link;

    @JsonProperty("userAgent")
    private final String userAgent;

    @JsonProperty("ipAddress")
    private final String ipAddress;

    @JsonCreator
    Click(
        @JsonProperty("link") String link,
        @JsonProperty("userAgent") String userAgent,
        @JsonProperty("ipAddress") String ipAddress) {
      this.link = link;
      this.userAgent = userAgent;
      this.ipAddress = ipAddress;
    }

    /**
     * The link.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> link() {
      return Optional.ofNullable(link);
    }

    /**
     * The user agent.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> userAgent() {
      return Optional.ofNullable(userAgent);
    }

    /**
     * The ip address.
     *
     * @return the value, or empty when there is none
     */
    public Optional<String> ipAddress() {
      return Optional.ofNullable(ipAddress);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      Click that = (Click) o;
      return Objects.equals(link, that.link)
          && Objects.equals(userAgent, that.userAgent)
          && Objects.equals(ipAddress, that.ipAddress);
    }

    @Override
    public int hashCode() {
      return Objects.hash(link, userAgent, ipAddress);
    }

    @Override
    public String toString() {
      return "Click{link=" + link + ", userAgent=" + userAgent + ", ipAddress=" + ipAddress + "}";
    }
  }
}
