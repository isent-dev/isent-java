package dev.isent.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.isent.IsentObject;
import dev.isent.internal.Values;
import java.util.List;
import java.util.Objects;

/** The ids of a batch of emails, in request order. */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class SendBatchResponse extends IsentObject {
  @JsonProperty("data")
  private final List<SendEmailResponse> data;

  @JsonCreator
  SendBatchResponse(@JsonProperty("data") List<SendEmailResponse> data) {
    this.data = Values.list(data);
  }

  /**
   * One id per email, in request order.
   *
   * @return the items, never null
   */
  public List<SendEmailResponse> data() {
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
    SendBatchResponse that = (SendBatchResponse) o;
    return Objects.equals(data, that.data);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(data);
  }

  @Override
  public String toString() {
    return "SendBatchResponse{data=" + data + "}";
  }
}
