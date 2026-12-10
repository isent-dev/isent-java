package dev.isent.spring;

import dev.isent.IsentAsyncClient;
import dev.isent.IsentClient;
import dev.isent.webhooks.WebhookVerifier;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * Auto-configures an {@link IsentClient} (and its {@link IsentAsyncClient}) from the {@code
 * isent.*} properties when an API key is configured ({@code isent.api-key} or {@code
 * ISENT_API_KEY}), and a {@link WebhookVerifier} when {@code isent.webhook.signing-secret} is set.
 * The two are independent: an app that only receives webhooks needs no API key. Each bean backs off
 * when you declare your own.
 */
@AutoConfiguration
@ConditionalOnClass(IsentClient.class)
@EnableConfigurationProperties(IsentProperties.class)
public class IsentAutoConfiguration {
  /** Creates the auto-configuration. */
  public IsentAutoConfiguration() {}

  /**
   * The client, when an API key is configured: {@code isent.api-key}, else {@code ISENT_API_KEY}.
   *
   * @param properties the {@code isent.*} properties
   * @param environment the environment, for {@code ISENT_API_KEY}
   * @param customizers the customizers, applied in order
   * @return the client
   */
  @Bean
  @ConditionalOnMissingBean
  @Conditional(ApiKeyCondition.class)
  public IsentClient isentClient(
      IsentProperties properties,
      Environment environment,
      ObjectProvider<IsentClientCustomizer> customizers) {
    String apiKey =
        hasText(properties.getApiKey())
            ? properties.getApiKey()
            : environment.getProperty(ApiKeyCondition.ENVIRONMENT_VARIABLE);
    IsentClient.Builder builder =
        IsentClient.builder().apiKey(apiKey).baseUrl(properties.getBaseUrl());
    if (properties.getTimeout() != null) {
      builder.timeout(properties.getTimeout());
    }
    if (properties.getMaxRetries() != null) {
      builder.maxRetries(properties.getMaxRetries());
    }
    builder.headers(properties.getHeaders());
    customizers.orderedStream().forEach(customizer -> customizer.customize(builder));
    return builder.build();
  }

  /**
   * The asynchronous client, sharing the client's configuration.
   *
   * @param client the client
   * @return the asynchronous client
   */
  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnBean(IsentClient.class)
  public IsentAsyncClient isentAsyncClient(IsentClient client) {
    return client.async();
  }

  /**
   * The webhook verifier for {@code isent.webhook.signing-secret}.
   *
   * @param properties the {@code isent.*} properties
   * @return the verifier
   */
  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(prefix = "isent.webhook", name = "signing-secret")
  public WebhookVerifier isentWebhookVerifier(IsentProperties properties) {
    IsentProperties.Webhook webhook = properties.getWebhook();
    return webhook.getTolerance() == null
        ? new WebhookVerifier(webhook.getSigningSecret())
        : new WebhookVerifier(webhook.getSigningSecret(), webhook.getTolerance());
  }

  private static boolean hasText(String value) {
    return value != null && !value.trim().isEmpty();
  }

  /** Matches when {@code isent.api-key} or {@code ISENT_API_KEY} holds a key. */
  static final class ApiKeyCondition extends SpringBootCondition {
    static final String PROPERTY = "isent.api-key";
    static final String ENVIRONMENT_VARIABLE = "ISENT_API_KEY";

    @Override
    public ConditionOutcome getMatchOutcome(
        ConditionContext context, AnnotatedTypeMetadata metadata) {
      Environment environment = context.getEnvironment();
      ConditionMessage.Builder message = ConditionMessage.forCondition("isent API key");
      for (String name : new String[] {PROPERTY, ENVIRONMENT_VARIABLE}) {
        if (hasText(environment.getProperty(name))) {
          return ConditionOutcome.match(message.foundExactly(name));
        }
      }
      return ConditionOutcome.noMatch(
          message
              .didNotFind("property or environment variable")
              .items(PROPERTY, ENVIRONMENT_VARIABLE));
    }
  }
}
