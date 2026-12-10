package dev.isent;

import java.util.Optional;

/**
 * Base of every object the API returns. The object a call returns carries the HTTP response it came
 * from: {@link #responseInfo()} gives its status and headers (rate limits, {@code
 * idempotent-replayed}, the request id).
 */
public abstract class IsentObject {
  private ResponseInfo responseInfo;

  /** For subclasses. */
  protected IsentObject() {}

  /**
   * The HTTP response this object came from: present on the object a call returns, empty on the
   * objects nested in it (the items of a list, for example) and on objects read from a webhook.
   *
   * @return the response, or empty
   */
  public final Optional<ResponseInfo> responseInfo() {
    return Optional.ofNullable(responseInfo);
  }

  final void attach(ResponseInfo info) {
    this.responseInfo = info;
  }
}
