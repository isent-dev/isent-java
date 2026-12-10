package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.cfg.PackageVersion;
import dev.isent.internal.Json;
import dev.isent.models.SendEmailParams;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * java.time on the wire with the SDK's own mapper only: no jackson-datatype-jsr310 on the
 * classpath, on every Jackson 2 version CI runs (-PjacksonVersion).
 */
class JavaTimeTest {
  @Test
  void runsOnTheExpectedJacksonWithoutTheJavaTimeModule() {
    assertThat(PackageVersion.VERSION.toString())
        .isEqualTo(System.getProperty("isent.jacksonVersion"));
    assertThatThrownBy(() -> Class.forName("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule"))
        .isInstanceOf(ClassNotFoundException.class);
  }

  /** Every builder method in the models package that takes a java.time type. */
  static Stream<Method> timeSetters() throws Exception {
    List<Method> out = new ArrayList<>();
    URL models = SendEmailParams.class.getResource("SendEmailParams.class");
    Path dir = Paths.get(models.toURI()).getParent();
    List<String> classes;
    try (Stream<Path> files = Files.list(dir)) {
      classes =
          files
              .map(f -> f.getFileName().toString())
              .filter(f -> f.endsWith("Params$Builder.class"))
              .collect(Collectors.toList());
    }
    for (String file : classes) {
      Class<?> builder = Class.forName("dev.isent.models." + file.replace(".class", ""));
      for (Method method : builder.getMethods()) {
        for (Class<?> type : method.getParameterTypes()) {
          if (type.getPackageName().equals("java.time")) {
            out.add(method);
          }
        }
      }
    }
    assertThat(out).isNotEmpty();
    return out.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("timeSetters")
  void everyTimeRequestFieldIsSentAsIso8601(Method setter) throws Exception {
    // Add a case here if a request field ever takes another java.time type.
    assertThat(setter.getParameterTypes()).containsExactly(Instant.class);
    Class<?> params = setter.getDeclaringClass().getEnclosingClass();
    Object builder = params.getMethod("builder").invoke(null);
    setter.invoke(builder, Instant.parse("2030-01-01T09:00:00.120Z"));
    if (params == SendEmailParams.class) {
      ((SendEmailParams.Builder) builder).to("amira@example.com");
    }
    Object built = builder.getClass().getMethod("build").invoke(builder);
    JsonNode wire = Json.mapper().valueToTree(built);
    assertThat(wire.get("scheduled_at").asText()).isEqualTo("2030-01-01T09:00:00.120Z");
  }

  @Test
  void anInstantGoesOverTheWireAsIso8601() throws Exception {
    try (StubServer server = new StubServer()) {
      server.enqueue(json(200, "{\"id\":\"em_1\"}"));
      server
          .client()
          .emails()
          .send(
              SendEmailParams.builder()
                  .to("amira@example.com")
                  .text("Hi")
                  .scheduledAt(Instant.parse("2030-01-01T09:00:00Z"))
                  .build());
      assertThat(Json.mapper().readTree(server.last().body).get("scheduled_at").asText())
          .isEqualTo("2030-01-01T09:00:00Z");
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("dev.isent.SpecCoverageTest#responseSchemas")
  void everyResponseDateIsReadWithAnyOffsetAndFraction(String schema) throws Exception {
    String sample = Json.mapper().writeValueAsString(Spec.sample(Spec.schemas().get(schema), 0));
    String offset = sample.replace("\"2026-12-03T10:00:00Z\"", "\"2026-12-03T12:00:00.123+02:00\"");
    String utc = sample.replace("\"2026-12-03T10:00:00Z\"", "\"2026-12-03T10:00:00.123Z\"");
    Object model = Json.mapper().readValue(offset, SpecCoverageTest.javaType(schema));
    JsonNode back = Json.mapper().valueToTree(model);
    assertThat(Spec.sameJson(back, Json.mapper().readTree(utc)))
        .as("%s:%n%s%nfrom%n%s", schema, back, offset)
        .isTrue();
  }
}
