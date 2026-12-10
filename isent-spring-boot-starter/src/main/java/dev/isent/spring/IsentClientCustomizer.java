package dev.isent.spring;

import dev.isent.IsentClient;

/**
 * Changes the auto-configured client's builder after the {@code isent.*} properties are applied:
 * declare one as a bean to set an {@link java.net.http.HttpClient} with a proxy, a header, or
 * anything the properties do not cover.
 */
@FunctionalInterface
public interface IsentClientCustomizer {
  /**
   * Customizes the builder.
   *
   * @param builder the builder, with the properties applied
   */
  void customize(IsentClient.Builder builder);
}
