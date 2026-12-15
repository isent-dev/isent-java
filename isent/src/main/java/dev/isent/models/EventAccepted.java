package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** An event the API accepted, with the automation runs it started. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class EventAccepted extends IsentObject {
  @JsonProperty("object")
  private final String object;

  @JsonProperty("event")
  private final String event;

  @JsonProperty("contact_id")
  private final String contactId;

  @JsonProperty("runs")
  private final List<AutomationRun> runs;

  @JsonProperty("limit_reached")
  private final Boolean limitReached;

  @JsonCreator
  EventAccepted(
      @JsonProperty("object") String object,
      @JsonProperty("event") String event,
      @JsonProperty("contact_id") String contactId,
      @JsonProperty("runs") List<AutomationRun> runs,
      @JsonProperty("limit_reached") Boolean limitReached) {
    this.object = object;
    this.event = event;
    this.contactId = contactId;
    this.runs = Values.list(runs);
    this.limitReached = limitReached;
  }

  /**
   * Always {@code "event"}.
   *
   * @return the value
   */
  public String object() {
    return object;
  }

  /**
   * The event.
   *
   * @return the value
   */
  public String event() {
    return event;
  }

  /**
   * The contact the event is about (created when the email was new).
   *
   * @return the value
   */
  public String contactId() {
    return contactId;
  }

  /**
   * The automation runs this event started.
   *
   * @return the items, never null
   */
  public List<AutomationRun> runs() {
    return runs;
  }

  /**
   * Whether the monthly allowance blocked additional matching runs.
   *
   * @return the flag, empty when absent
   */
  public Optional<Boolean> limitReached() {
    return Optional.ofNullable(limitReached);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EventAccepted that = (EventAccepted) o;
    return Objects.equals(object, that.object)
        && Objects.equals(event, that.event)
        && Objects.equals(contactId, that.contactId)
        && Objects.equals(runs, that.runs)
        && Objects.equals(limitReached, that.limitReached);
  }

  @Override
  public int hashCode() {
    return Objects.hash(object, event, contactId, runs, limitReached);
  }

  @Override
  public String toString() {
    return "EventAccepted{object="
        + object
        + ", event="
        + event
        + ", contactId="
        + contactId
        + ", runs="
        + runs
        + ", limitReached="
        + limitReached
        + "}";
  }
}
