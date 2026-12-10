package dev.isent.spring;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import dev.isent.IsentAsyncClient;
import dev.isent.IsentClient;
import dev.isent.IsentException;
import dev.isent.webhooks.WebhookVerifier;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class IsentAutoConfigurationTest {
  private final ApplicationContextRunner runner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(IsentAutoConfiguration.class));

  @Test
  void createsTheClientsFromProperties() throws Exception {
    HttpServer server =
        HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    List<String> seen = new CopyOnWriteArrayList<>();
    server.createContext(
        "/",
        exchange -> {
          seen.add(
              exchange.getRequestURI().getPath()
                  + " "
                  + exchange.getRequestHeaders().getFirst("Authorization")
                  + " "
                  + exchange.getRequestHeaders().getFirst("X-App")
                  + " "
                  + exchange.getRequestHeaders().getFirst("X-Custom"));
          byte[] body =
              "{\"object\":\"list\",\"has_more\":false,\"data\":[]}"
                  .getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("content-type", "application/json");
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      runner
          .withPropertyValues(
              "isent.api-key=is_test_spring",
              "isent.base-url=http://127.0.0.1:" + server.getAddress().getPort() + "/v1",
              "isent.timeout=5s",
              "isent.max-retries=0",
              "isent.headers.X-App=shop")
          .withBean(IsentClientCustomizer.class, () -> builder -> builder.header("X-Custom", "yes"))
          .run(context -> {
            assertThat(context)
                .hasSingleBean(IsentClient.class)
                .hasSingleBean(IsentAsyncClient.class);
            assertThat(context).doesNotHaveBean(WebhookVerifier.class);
            IsentClient client = context.getBean(IsentClient.class);
            assertThat(context.getBean(IsentAsyncClient.class)).isSameAs(client.async());
            client.domains().list();
            assertThat(seen).containsExactly("/v1/domains Bearer is_test_spring shop yes");
            assertThat(context.getBean(IsentProperties.class).toString())
                .doesNotContain("is_test_spring");
          });
    } finally {
      server.stop(0);
    }
  }

  @Test
  void anAppThatOnlyReceivesWebhooksStartsWithoutAnApiKey() {
    // Run only where ISENT_API_KEY is not set, as in CI.
    org.junit.jupiter.api.Assumptions.assumeTrue(System.getenv("ISENT_API_KEY") == null);
    runner
        .withPropertyValues(
            "isent.webhook.signing-secret=whsec_aXNlbnQgdGVzdCB2ZWN0b3JzLCBub3QgYSByZWFsIHNlY3JldA==")
        .run(context -> {
          assertThat(context).hasNotFailed();
          assertThat(context).hasSingleBean(WebhookVerifier.class);
          assertThat(context)
              .doesNotHaveBean(IsentClient.class)
              .doesNotHaveBean(IsentAsyncClient.class);
        });
    runner
        .withPropertyValues("isent.api-key=  ")
        .run(context -> {
          assertThat(context).hasNotFailed();
          assertThat(context).doesNotHaveBean(IsentClient.class);
        });
  }

  @Test
  void theKeyMayComeFromIsentApiKey() {
    runner
        .withSystemProperties("ISENT_API_KEY=is_test_environment")
        .run(context -> {
          assertThat(context).hasNotFailed();
          assertThat(context)
              .hasSingleBean(IsentClient.class)
              .hasSingleBean(IsentAsyncClient.class)
              .doesNotHaveBean(WebhookVerifier.class);
        });
  }

  @Test
  void aBlankKeyFromACustomizerFailsStartUpWithAnExplanation() {
    // Run only where ISENT_API_KEY is not set, as in CI.
    org.junit.jupiter.api.Assumptions.assumeTrue(System.getenv("ISENT_API_KEY") == null);
    runner
        .withPropertyValues("isent.api-key=is_test_spring")
        .withBean(IsentClientCustomizer.class, () -> builder -> builder.apiKey(" "))
        .run(context -> {
          assertThat(context).hasFailed();
          Throwable failure = context.getStartupFailure();
          IsentException cause = findCause(failure);
          assertThat(cause.name()).isEqualTo("missing_api_key");
          FailureAnalysis analysis = new MissingApiKeyFailureAnalyzer().analyze(failure);
          assertThat(analysis).isNotNull();
          assertThat(analysis.getAction()).contains("isent.api-key");
        });
    assertThat(new MissingApiKeyFailureAnalyzer().analyze(new IsentException("timeout", "slow")))
        .isNull();
  }

  private static IsentException findCause(Throwable failure) {
    for (Throwable t = failure; t != null; t = t.getCause()) {
      if (t instanceof IsentException) {
        return (IsentException) t;
      }
    }
    throw new AssertionError("no IsentException in " + failure);
  }

  @Test
  void aWebhookVerifierWhenASecretIsSet() {
    runner
        .withPropertyValues(
            "isent.api-key=is_test_spring",
            "isent.webhook.signing-secret=whsec_aXNlbnQgdGVzdCB2ZWN0b3JzLCBub3QgYSByZWFsIHNlY3JldA==",
            "isent.webhook.tolerance=10m")
        .run(context -> {
          assertThat(context).hasSingleBean(WebhookVerifier.class);
          assertThat(context.getBean(WebhookVerifier.class).toString()).contains("PT10M");
          assertThat(context.getBean(IsentProperties.class).getWebhook().toString())
              .doesNotContain("whsec_");
        });
    runner
        .withPropertyValues(
            "isent.api-key=is_test_spring",
            "isent.webhook.signing-secret=whsec_aXNlbnQgdGVzdCB2ZWN0b3JzLCBub3QgYSByZWFsIHNlY3JldA==")
        .run(context ->
            assertThat(context.getBean(WebhookVerifier.class).toString()).contains("PT5M"));
  }

  @Test
  void yourOwnBeansWin() {
    runner
        .withUserConfiguration(OwnClient.class)
        .run(context -> {
          assertThat(context).hasSingleBean(IsentClient.class);
          assertThat(context.getBean(IsentClient.class))
              .isSameAs(context.getBean(OwnClient.class).client);
        });
  }

  @Configuration(proxyBeanMethods = false)
  static class OwnClient {
    final IsentClient client = IsentClient.builder().apiKey("is_test_own").build();

    @Bean
    IsentClient myClient() {
      return client;
    }
  }
}
