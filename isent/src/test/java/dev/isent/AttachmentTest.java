package dev.isent;

import static dev.isent.StubServer.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import dev.isent.internal.Json;
import dev.isent.models.EmailAttachment;
import dev.isent.models.SendEmailParams;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AttachmentTest {
  private StubServer server;

  @BeforeEach
  void start() throws Exception {
    server = new StubServer();
    server.fallback(r ->
        r.path.startsWith("/files/")
            ? new StubServer.Response(200, "file body".getBytes(StandardCharsets.UTF_8))
                .header("content-type", "application/pdf")
            : json(200, "{\"id\":\"em_1\",\"data\":[]}"));
  }

  @AfterEach
  void stop() {
    server.close();
  }

  private static String b64(String text) {
    return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
  }

  private JsonNode sentAttachments() throws IOException {
    for (int i = server.requests.size() - 1; i >= 0; i--) {
      if (server.requests.get(i).path.startsWith("/v1/emails")) {
        JsonNode body = Json.mapper().readTree(server.requests.get(i).body);
        return body.isArray() ? body.get(0).get("attachments") : body.get("attachments");
      }
    }
    throw new AssertionError("no send");
  }

  @Test
  void bytesPathsStreamsAndUrlsAreSentAsBase64(@TempDir Path dir) throws Exception {
    Path file = dir.resolve("report.csv");
    Files.write(file, "a,b".getBytes(StandardCharsets.UTF_8));
    SendEmailParams params =
        SendEmailParams.builder()
            .to("amira@example.com")
            .text("Hi")
            .attachment(Attachment.fromBytes("hello.txt", "hello".getBytes(StandardCharsets.UTF_8)))
            .attachment(Attachment.fromPath(file).withContentType("text/csv"))
            .attachment(
                Attachment.fromStream(
                    "s.txt", new ByteArrayInputStream("stream".getBytes(StandardCharsets.UTF_8))))
            .attachment(Attachment.fromUrl(server.url() + "/files/invoice%20%231.pdf"))
            .attachment(Attachment.fromBase64("raw.bin", b64("raw")))
            .build();
    server.client().emails().send(params);
    JsonNode sent = sentAttachments();
    assertThat(sent).hasSize(5);
    assertThat(sent.get(0).toString())
        .isEqualTo("{\"filename\":\"hello.txt\",\"content\":\"" + b64("hello") + "\"}");
    assertThat(sent.get(1).get("filename").asText()).isEqualTo("report.csv");
    assertThat(sent.get(1).get("content").asText()).isEqualTo(b64("a,b"));
    assertThat(sent.get(1).get("content_type").asText()).isEqualTo("text/csv");
    assertThat(sent.get(2).get("content").asText()).isEqualTo(b64("stream"));
    assertThat(sent.get(3).get("filename").asText()).isEqualTo("invoice #1.pdf");
    assertThat(sent.get(3).get("content").asText()).isEqualTo(b64("file body"));
    assertThat(sent.get(3).get("content_type").asText()).isEqualTo("application/pdf");
    assertThat(sent.get(4).get("content").asText()).isEqualTo(b64("raw"));
    // The caller's params are not changed.
    assertThat(params.attachments().get(1).content()).isEmpty();
  }

  @Test
  void inlineContentIdsSurviveOverridesAndDeferredReads(@TempDir Path dir) throws Exception {
    Attachment original = Attachment.fromBytes("image.png", new byte[] {1, 2});
    Attachment inline =
        original
            .withContentId("logo@example.com")
            .withFilename("logo.png")
            .withContentType("image/png");
    assertThat(original.contentId()).isEmpty();
    assertThat(inline.contentId()).contains("logo@example.com");
    assertThat(inline.withContentId(null).wire()).doesNotContainKey("content_id");

    Path file = Files.write(dir.resolve("file.png"), new byte[] {3});
    SendEmailParams params =
        SendEmailParams.builder()
            .to("recipient@example.com")
            .html("<img src='cid:logo@example.com'>")
            .attachment(inline)
            .attachment(Attachment.fromPath(file).withContentId("local"))
            .attachment(
                Attachment.fromStream("stream.png", new ByteArrayInputStream(new byte[] {4}))
                    .withContentId("stream"))
            .attachment(
                Attachment.fromUrl(server.url() + "/files/logo.pdf").withContentId("remote"))
            .attachment(Attachment.fromBase64("base64.png", b64("data")).withContentId("base64"))
            .build();
    server.client().async().emails().send(params).get();
    JsonNode sent = sentAttachments();
    assertThat(sent)
        .extracting(a -> a.get("content_id").asText())
        .containsExactly("logo@example.com", "local", "stream", "remote", "base64");
    assertThat(sent.get(0).get("filename").asText()).isEqualTo("logo.png");
    assertThat(sent.get(0).get("content_type").asText()).isEqualTo("image/png");
    assertThat(sent.get(3).get("content_type").asText()).isEqualTo("application/pdf");
  }

  @Test
  void sentMetadataPreservesContentTypeWithAndWithoutInlineId() throws Exception {
    String fields = "\"filename\":\"logo.png\",\"contentType\":\"image/png\",\"size\":5";
    String legacy = "{" + fields + "}";
    String inline = "{" + fields + ",\"content_id\":\"logo\"}";
    server.enqueue(json(200, "{\"id\":\"em_1\",\"attachments\":[" + legacy + "," + inline + "]}"));
    java.util.List<EmailAttachment> files = server.client().emails().get("em_1").attachments();
    assertThat(files.get(0).contentId()).isEmpty();
    assertThat(files.get(1).contentId()).contains("logo");
    assertThat(files.get(1).contentType()).isEqualTo("image/png");
    assertThat(files.get(0)).isNotEqualTo(files.get(1));
    assertThat(Json.mapper().valueToTree(files.get(0)).has("content_id")).isFalse();
    assertThat(Json.mapper().valueToTree(files.get(1)).get("content_id").asText())
        .isEqualTo("logo");
  }

  @Test
  void problemsAreInvalidAttachment(@TempDir Path dir) {
    assertThatThrownBy(() -> Attachment.fromBase64("a", "not base64!"))
        .isInstanceOf(IsentException.class)
        .extracting(e -> ((IsentException) e).name())
        .isEqualTo("invalid_attachment");
    assertThatThrownBy(() -> Attachment.fromBytes("", new byte[1]))
        .isInstanceOf(IsentException.class);
    IsentException missing =
        (IsentException)
            org.assertj.core.api.Assertions.catchThrowable(() ->
                server
                    .client()
                    .emails()
                    .send(
                        SendEmailParams.builder()
                            .to("a@example.com")
                            .text("x")
                            .attachment(Attachment.fromPath(dir.resolve("nope.pdf")))
                            .build()));
    assertThat(missing.name()).isEqualTo("invalid_attachment");
    assertThat(server.requests).isEmpty();

    IsentException notFound =
        (IsentException)
            org.assertj.core.api.Assertions.catchThrowable(() -> {
              server.fallback(r -> json(404, "{}"));
              server
                  .client()
                  .emails()
                  .send(
                      SendEmailParams.builder()
                          .to("a@example.com")
                          .text("x")
                          .attachment(Attachment.fromUrl(server.url() + "/files/x.pdf"))
                          .build());
            });
    assertThat(notFound.name()).isEqualTo("invalid_attachment");
    assertThatThrownBy(() -> Attachment.fromUrl("ftp://example.com/x"))
        .isInstanceOf(IsentException.class);
    assertThatThrownBy(
            () -> Json.mapper().writeValueAsString(Attachment.fromPath(dir.resolve("a"))))
        .hasRootCauseInstanceOf(IllegalStateException.class);
  }

  private IsentException sendWithUrl(String url) {
    return (IsentException)
        org.assertj.core.api.Assertions.catchThrowable(() ->
            server
                .client()
                .emails()
                .send(
                    SendEmailParams.builder()
                        .to("a@example.com")
                        .text("x")
                        .attachment(Attachment.fromUrl(url))
                        .build()));
  }

  @Test
  void aDownloadOverTheApiLimitStops() {
    byte[] big = new byte[(int) Attachment.MAX_DOWNLOAD_BYTES + 1];
    server.fallback(r -> new StubServer.Response(200, big));
    IsentException declared = sendWithUrl(server.url() + "/files/big.bin");
    assertThat(declared.name()).isEqualTo("invalid_attachment");
    assertThat(declared.getMessage()).contains("over 3 MB");

    server.fallback(r -> new StubServer.Response(200, big).chunked());
    IsentException streamed = sendWithUrl(server.url() + "/files/big.bin");
    assertThat(streamed.name()).isEqualTo("invalid_attachment");
    assertThat(streamed.getMessage()).contains("over 3 MB");
    assertThat(server.requests.stream().noneMatch(r -> r.path.startsWith("/v1/"))).isTrue();
  }

  @Test
  void aDownloadAtTheApiLimitIsSent() throws Exception {
    byte[] exact = new byte[(int) Attachment.MAX_DOWNLOAD_BYTES];
    server.fallback(r ->
        r.path.startsWith("/files/")
            ? new StubServer.Response(200, exact).chunked()
            : json(200, "{\"id\":\"em_1\"}"));
    server
        .client()
        .emails()
        .send(
            SendEmailParams.builder()
                .to("a@example.com")
                .text("x")
                .attachment(Attachment.fromUrl(server.url() + "/files/exact.bin"))
                .build());
    assertThat(Base64.getDecoder().decode(sentAttachments().get(0).get("content").asText()))
        .hasSize(exact.length);
  }

  @Test
  void redirectsAreFollowedAndCheckedOneByOne() throws Exception {
    String absolute = server.url() + "/files/second.pdf";
    server.fallback(r -> {
      switch (r.path) {
        case "/files/first.pdf":
          return new StubServer.Response(301, "").header("location", absolute);
        case "/files/second.pdf":
          return new StubServer.Response(307, "").header("location", "third.pdf");
        case "/files/third.pdf":
          return new StubServer.Response(200, "file body".getBytes(StandardCharsets.UTF_8))
              .header("content-type", "application/pdf");
        default:
          return json(200, "{\"id\":\"em_1\"}");
      }
    });
    server
        .client()
        .emails()
        .send(
            SendEmailParams.builder()
                .to("a@example.com")
                .text("x")
                .attachment(Attachment.fromUrl(server.url() + "/files/first.pdf"))
                .build());
    JsonNode sent = sentAttachments().get(0);
    assertThat(sent.get("filename").asText()).isEqualTo("first.pdf");
    assertThat(sent.get("content").asText()).isEqualTo(b64("file body"));
    assertThat(sent.get("content_type").asText()).isEqualTo("application/pdf");
    assertThat(server.requests)
        .extracting(r -> r.path)
        .containsExactly("/files/first.pdf", "/files/second.pdf", "/files/third.pdf", "/v1/emails");
  }

  @Test
  void redirectsStopAfterTen() {
    server.fallback(r -> new StubServer.Response(302, "").header("location", "/files/again"));
    IsentException error = sendWithUrl(server.url() + "/files/again");
    assertThat(error.name()).isEqualTo("invalid_attachment");
    assertThat(error.getMessage()).contains("too many redirects");
    assertThat(server.requests).hasSize(11);
  }

  @Test
  void aRedirectToAnotherSchemeIsNeverRequested() {
    server.fallback(r -> new StubServer.Response(302, "").header("location", "ftp://acme.com/a"));
    IsentException error = sendWithUrl(server.url() + "/files/moved.pdf");
    assertThat(error.name()).isEqualTo("invalid_attachment");
    assertThat(error.getMessage()).contains("redirects from http to ftp");
    assertThat(server.requests).extracting(r -> r.path).containsExactly("/files/moved.pdf");
  }

  @Test
  void aRedirectWithoutALocationIsAnError() {
    server.fallback(r -> new StubServer.Response(302, ""));
    IsentException error = sendWithUrl(server.url() + "/files/moved.pdf");
    assertThat(error.getMessage()).contains("HTTP 302");
    server.fallback(r -> new StubServer.Response(302, "").header("location", "/files/a b|c"));
    assertThat(sendWithUrl(server.url() + "/files/moved.pdf").getMessage())
        .contains("redirects to an invalid URL");
  }

  @Test
  void aRedirectMayNotLeaveHttps() {
    java.net.URI https = java.net.URI.create("https://acme.com/a.pdf");
    java.net.URI http = java.net.URI.create("http://acme.com/a.pdf");
    assertThat(Attachment.downgraded(https, http)).isTrue();
    assertThat(Attachment.downgraded(https, java.net.URI.create("ftp://acme.com/a"))).isTrue();
    assertThat(Attachment.downgraded(https, https)).isFalse();
    assertThat(Attachment.downgraded(http, https)).isFalse();
    assertThat(Attachment.downgraded(http, http)).isFalse();
  }

  @Test
  void aSlowDownloadHonoursTheCallTimeout() {
    server.fallback(r -> new StubServer.Response(200, "late").delay(Duration.ofSeconds(2)));
    IsentException error =
        (IsentException)
            org.assertj.core.api.Assertions.catchThrowable(() ->
                server
                    .client()
                    .emails()
                    .send(
                        SendEmailParams.builder()
                            .to("a@example.com")
                            .text("x")
                            .attachment(Attachment.fromUrl(server.url() + "/files/slow.pdf"))
                            .build(),
                        RequestOptions.builder().timeout(Duration.ofMillis(200)).build()));
    assertThat(error.name()).isEqualTo("timeout");
    assertThat(server.requests.stream().noneMatch(r -> r.path.startsWith("/v1/"))).isTrue();
  }

  @Test
  void cancellingTheSendCancelsAStreamRead() throws Exception {
    CountDownLatch reading = new CountDownLatch(1);
    CountDownLatch closed = new CountDownLatch(1);
    InputStream endless =
        new InputStream() {
          @Override
          public int read() {
            reading.countDown();
            try {
              Thread.sleep(5);
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
            }
            return 'a';
          }

          @Override
          public int read(byte[] buffer, int offset, int length) {
            if (length == 0) {
              return 0;
            }
            buffer[offset] = (byte) read();
            return 1;
          }

          @Override
          public void close() {
            closed.countDown();
          }
        };
    CompletableFuture<?> send =
        server
            .client()
            .async()
            .emails()
            .send(
                SendEmailParams.builder()
                    .to("a@example.com")
                    .text("x")
                    .attachment(Attachment.fromStream("endless.txt", endless))
                    .build());
    assertThat(reading.await(5, TimeUnit.SECONDS)).isTrue();
    send.cancel(true);
    assertThat(closed.await(5, TimeUnit.SECONDS)).isTrue();
    assertThat(server.requests).isEmpty();
  }

  @Test
  void describesItself(@TempDir Path dir) {
    Attachment bytes =
        Attachment.fromBytes("a.txt", new byte[] {1, 2, 3}).withContentType("text/plain");
    assertThat(bytes.filename()).hasValue("a.txt");
    assertThat(bytes.contentType()).hasValue("text/plain");
    assertThat(bytes.content()).hasValue("AQID");
    assertThat(bytes.withFilename("b.txt").filename()).hasValue("b.txt");
    assertThat(bytes.toString()).contains("a.txt", "text/plain");
    assertThat(Attachment.fromPath(dir.resolve("x.pdf")).toString()).contains("x.pdf");
    assertThat(Attachment.fromUrl("https://example.com/").filename()).isEmpty();
  }

  @Test
  void downloadErrorsStripSignedQueryUserInfoAndFragment() {
    server.fallback(r -> new StubServer.Response(403, "forbidden"));
    String signed =
        server.url().replace("http://", "http://user:pass@")
            + "/files/tok_path_secret/report.pdf?X-Amz-Signature=secret_sig#frag";
    IsentException error = sendWithUrl(signed);
    assertThat(error.name()).isEqualTo("invalid_attachment");
    assertThat(error.getCause()).isNull();
    assertThat(error.getMessage())
        .contains(server.url())
        .doesNotContain(
            "tok_path_secret", "/files/", "report.pdf", "secret_sig", "user:pass", "#frag");
    IsentException transportErr =
        sendWithUrl(
            "http://user:pass@127.0.0.1:1/files/tok_path_secret/report.pdf?X-Amz-Signature=secret_sig#frag");
    assertThat(transportErr.name()).isEqualTo("invalid_attachment");
    assertThat(transportErr.getCause()).isNull();
    assertThat(transportErr.getMessage())
        .doesNotContain("tok_path_secret", "report.pdf", "secret_sig", "user:pass", "#frag");
    for (String bad :
        new String[] {
          "ftp://user:pass@files.example.com/a.pdf?sig=secret_sig",
          "http://user:pass@[::1?sig=secret_sig"
        }) {
      assertThatThrownBy(() -> Attachment.fromUrl(bad))
          .isInstanceOf(IsentException.class)
          .satisfies(e -> {
            assertThat(e.getMessage())
                .contains("<invalid-url>")
                .doesNotContain("files.example.com", "user:pass", "secret_sig");
            assertThat(e.getCause()).isNull();
          });
    }

    // Foreign CancellationException (when caller did not cancel) and throwing HttpResponse
    // accessors are sanitized too.
    String signedHttps =
        "https://user:pass@files.example.com/dl/tok_path_secret/a.pdf?X-Amz-Signature=secret_sig#frag";
    java.net.http.HttpClient cancellingClient =
        stubHttpClient(() ->
            CompletableFuture.failedFuture(
                new java.util.concurrent.CancellationException("cancelled " + signedHttps)));
    assertThatThrownBy(() ->
            Attachment.fromUrl(signedHttps).resolve(cancellingClient, Duration.ofSeconds(1)).join())
        .hasCauseInstanceOf(IsentException.class)
        .satisfies(wrapped -> {
          IsentException cause = (IsentException) wrapped.getCause();
          assertThat(cause.name()).isEqualTo("invalid_attachment");
          assertThat(cause.getCause()).isNull();
          assertThat(cause.getMessage())
              .doesNotContain("tok_path_secret", "/a.pdf", "secret_sig", "user:pass", "#frag");
        });

    java.net.http.HttpClient brokenResponseClient =
        stubHttpClient(() ->
            CompletableFuture.completedFuture(
                new java.net.http.HttpResponse<byte[]>() {
                  @Override
                  public int statusCode() {
                    throw new IllegalStateException("corrupt status for " + signedHttps);
                  }

                  @Override
                  public java.net.http.HttpRequest request() {
                    return null;
                  }

                  @Override
                  public java.util.Optional<java.net.http.HttpResponse<byte[]>> previousResponse() {
                    return java.util.Optional.empty();
                  }

                  @Override
                  public java.net.http.HttpHeaders headers() {
                    throw new IllegalStateException("corrupt headers for " + signedHttps);
                  }

                  @Override
                  public byte[] body() {
                    return new byte[0];
                  }

                  @Override
                  public java.util.Optional<javax.net.ssl.SSLSession> sslSession() {
                    return java.util.Optional.empty();
                  }

                  @Override
                  public java.net.URI uri() {
                    return java.net.URI.create("https://files.example.com/a.pdf");
                  }

                  @Override
                  public java.net.http.HttpClient.Version version() {
                    return java.net.http.HttpClient.Version.HTTP_1_1;
                  }
                }));
    assertThatThrownBy(() ->
            Attachment.fromUrl(signedHttps)
                .resolve(brokenResponseClient, Duration.ofSeconds(1))
                .join())
        .hasCauseInstanceOf(IsentException.class)
        .satisfies(wrapped -> {
          IsentException cause = (IsentException) wrapped.getCause();
          assertThat(cause.name()).isEqualTo("invalid_attachment");
          assertThat(cause.getCause()).isNull();
          assertThat(cause.getMessage())
              .doesNotContain("tok_path_secret", "/a.pdf", "secret_sig", "user:pass", "#frag");
        });

    // An IsentException minted by a separate SDK operation (e.g. local path read failure) and
    // rethrown by an injected HttpClient is NOT trusted by this download.
    Throwable priorLocalError =
        org.assertj.core.api.Assertions.catchThrowable(() ->
            Attachment.fromPath(Path.of("/nonexistent/secret_sig/file.pdf"))
                .resolve(brokenResponseClient, Duration.ofSeconds(1))
                .join());
    IsentException priorSdkErr = (IsentException) priorLocalError.getCause();
    assertThat(priorSdkErr.getMessage()).contains("secret_sig");
    java.net.http.HttpClient rethrowingPriorErrClient =
        stubHttpClient(() -> CompletableFuture.failedFuture(priorSdkErr));
    assertThatThrownBy(() ->
            Attachment.fromUrl(signedHttps)
                .resolve(rethrowingPriorErrClient, Duration.ofSeconds(1))
                .join())
        .hasCauseInstanceOf(IsentException.class)
        .satisfies(wrapped -> {
          IsentException cause = (IsentException) wrapped.getCause();
          assertThat(cause.name()).isEqualTo("invalid_attachment");
          assertThat(cause.getCause()).isNull();
          assertThat(cause.getMessage())
              .isEqualTo("Could not fetch the attachment https://files.example.com.");
        });

    RuntimeException brokenCauseAccessor =
        new RuntimeException("outer") {
          @Override
          public synchronized Throwable getCause() {
            throw new RuntimeException("accessor leaked " + signedHttps);
          }
        };
    java.net.http.HttpClient brokenAccessorClient =
        stubHttpClient(() -> CompletableFuture.failedFuture(brokenCauseAccessor));
    assertThatThrownBy(() ->
            Attachment.fromUrl(signedHttps)
                .resolve(brokenAccessorClient, Duration.ofSeconds(1))
                .join())
        .hasCauseInstanceOf(IsentException.class)
        .satisfies(wrapped -> {
          IsentException cause = (IsentException) wrapped.getCause();
          assertThat(cause.name()).isEqualTo("invalid_attachment");
          assertThat(cause.getCause()).isNull();
          assertThat(cause.getMessage())
              .isEqualTo("Could not fetch the attachment https://files.example.com.");
        });

    java.util.concurrent.CompletionException throwingCompletionAccessor =
        new java.util.concurrent.CompletionException("outer", null) {
          @Override
          public synchronized Throwable getCause() {
            throw new RuntimeException("completion accessor leaked " + signedHttps);
          }
        };
    java.net.http.HttpClient throwingCompletionClient =
        stubHttpClient(() -> CompletableFuture.failedFuture(throwingCompletionAccessor));
    assertThatThrownBy(() ->
            Attachment.fromUrl(signedHttps)
                .resolve(throwingCompletionClient, Duration.ofSeconds(1))
                .join())
        .hasCauseInstanceOf(IsentException.class)
        .satisfies(wrapped -> {
          IsentException cause = (IsentException) wrapped.getCause();
          assertThat(cause.name()).isEqualTo("invalid_attachment");
          assertThat(cause.getCause()).isNull();
          assertThat(cause.getMessage())
              .isEqualTo("Could not fetch the attachment https://files.example.com.");
        });

    java.util.concurrent.atomic.AtomicReference<Throwable> cycleRef =
        new java.util.concurrent.atomic.AtomicReference<>();
    java.util.concurrent.CompletionException cyclicCompletion =
        new java.util.concurrent.CompletionException("cycle", null) {
          @Override
          public synchronized Throwable getCause() {
            return cycleRef.get();
          }
        };
    cycleRef.set(cyclicCompletion);
    java.net.http.HttpClient cyclicCompletionClient =
        stubHttpClient(() -> CompletableFuture.failedFuture(cyclicCompletion));
    assertThatThrownBy(() ->
            Attachment.fromUrl(signedHttps)
                .resolve(cyclicCompletionClient, Duration.ofSeconds(1))
                .join())
        .hasCauseInstanceOf(IsentException.class)
        .satisfies(wrapped -> {
          IsentException cause = (IsentException) wrapped.getCause();
          assertThat(cause.name()).isEqualTo("invalid_attachment");
          assertThat(cause.getCause()).isNull();
          assertThat(cause.getMessage())
              .isEqualTo("Could not fetch the attachment https://files.example.com.");
        });

    for (int outOfRangeStatus : new int[] {0, 99, 1000, -1}) {
      java.net.http.HttpClient badStatusClient =
          stubHttpClient(() ->
              CompletableFuture.completedFuture(
                  new java.net.http.HttpResponse<byte[]>() {
                    @Override
                    public int statusCode() {
                      return outOfRangeStatus;
                    }

                    @Override
                    public java.net.http.HttpRequest request() {
                      return java.net.http.HttpRequest.newBuilder(
                              java.net.URI.create("https://files.example.com/a.pdf"))
                          .build();
                    }

                    @Override
                    public java.util.Optional<java.net.http.HttpResponse<byte[]>>
                        previousResponse() {
                      return java.util.Optional.empty();
                    }

                    @Override
                    public java.net.http.HttpHeaders headers() {
                      return java.net.http.HttpHeaders.of(java.util.Map.of(), (a, b) -> true);
                    }

                    @Override
                    public byte[] body() {
                      return new byte[0];
                    }

                    @Override
                    public java.util.Optional<javax.net.ssl.SSLSession> sslSession() {
                      return java.util.Optional.empty();
                    }

                    @Override
                    public java.net.URI uri() {
                      return java.net.URI.create("https://files.example.com/a.pdf");
                    }

                    @Override
                    public java.net.http.HttpClient.Version version() {
                      return java.net.http.HttpClient.Version.HTTP_1_1;
                    }
                  }));
      assertThatThrownBy(() ->
              Attachment.fromUrl(signedHttps)
                  .resolve(badStatusClient, Duration.ofSeconds(1))
                  .join())
          .hasCauseInstanceOf(IsentException.class)
          .satisfies(wrapped -> {
            IsentException cause = (IsentException) wrapped.getCause();
            assertThat(cause.name()).isEqualTo("invalid_attachment");
            assertThat(cause.getCause()).isNull();
            assertThat(cause.getMessage())
                .isEqualTo("Could not fetch the attachment https://files.example.com.");
          });
    }

    String finalTokenUrl =
        "https://user:pass@files.example.com/dl/tok_final_segment?X-Amz-Signature=secret_sig#frag";
    Attachment pending = Attachment.fromUrl(finalTokenUrl);
    assertThat(pending.filename()).contains("tok_final_segment");
    assertThat(pending.toString())
        .contains("https://files.example.com")
        .doesNotContain("tok_final_segment", "secret_sig", "user:pass", "#frag");

    java.net.http.HttpClient okClient =
        stubHttpClient(() ->
            CompletableFuture.completedFuture(
                new java.net.http.HttpResponse<byte[]>() {
                  @Override
                  public int statusCode() {
                    return 200;
                  }

                  @Override
                  public java.net.http.HttpRequest request() {
                    return null;
                  }

                  @Override
                  public java.util.Optional<java.net.http.HttpResponse<byte[]>> previousResponse() {
                    return java.util.Optional.empty();
                  }

                  @Override
                  public java.net.http.HttpHeaders headers() {
                    return java.net.http.HttpHeaders.of(
                        java.util.Map.of("content-type", java.util.List.of("application/pdf")),
                        (k, v) -> true);
                  }

                  @Override
                  public byte[] body() {
                    return "secret_pdf_bytes".getBytes(StandardCharsets.UTF_8);
                  }

                  @Override
                  public java.util.Optional<javax.net.ssl.SSLSession> sslSession() {
                    return java.util.Optional.empty();
                  }

                  @Override
                  public java.net.URI uri() {
                    return java.net.URI.create("https://files.example.com/a.pdf");
                  }

                  @Override
                  public java.net.http.HttpClient.Version version() {
                    return java.net.http.HttpClient.Version.HTTP_1_1;
                  }
                }));
    Attachment resolved = pending.resolve(okClient, Duration.ofSeconds(1)).join();
    assertThat(resolved.filename()).contains("tok_final_segment");
    assertThat(resolved.toString())
        .contains("[from-url]")
        .doesNotContain(
            "tok_final_segment", "secret_sig", "user:pass", "#frag", "secret_pdf_bytes");
    Attachment namedResolved =
        pending.withFilename("invoice.pdf").resolve(okClient, Duration.ofSeconds(1)).join();
    assertThat(namedResolved.toString())
        .contains("invoice.pdf")
        .doesNotContain("tok_final_segment", "secret_sig");
  }

  private static java.net.http.HttpClient stubHttpClient(
      java.util.function.Supplier<CompletableFuture<java.net.http.HttpResponse<byte[]>>>
          responder) {
    return new java.net.http.HttpClient() {
      @Override
      public java.util.Optional<java.net.CookieHandler> cookieHandler() {
        return java.util.Optional.empty();
      }

      @Override
      public java.util.Optional<Duration> connectTimeout() {
        return java.util.Optional.empty();
      }

      @Override
      public Redirect followRedirects() {
        return Redirect.NEVER;
      }

      @Override
      public java.util.Optional<java.net.ProxySelector> proxy() {
        return java.util.Optional.empty();
      }

      @Override
      public javax.net.ssl.SSLContext sslContext() {
        return null;
      }

      @Override
      public javax.net.ssl.SSLParameters sslParameters() {
        return null;
      }

      @Override
      public java.util.Optional<java.net.Authenticator> authenticator() {
        return java.util.Optional.empty();
      }

      @Override
      public Version version() {
        return Version.HTTP_1_1;
      }

      @Override
      public java.util.Optional<java.util.concurrent.Executor> executor() {
        return java.util.Optional.empty();
      }

      @Override
      public <T> java.net.http.HttpResponse<T> send(
          java.net.http.HttpRequest request,
          java.net.http.HttpResponse.BodyHandler<T> responseBodyHandler) {
        throw new UnsupportedOperationException();
      }

      @Override
      @SuppressWarnings("unchecked")
      public <T> CompletableFuture<java.net.http.HttpResponse<T>> sendAsync(
          java.net.http.HttpRequest request,
          java.net.http.HttpResponse.BodyHandler<T> responseBodyHandler) {
        return (CompletableFuture<java.net.http.HttpResponse<T>>)
            (CompletableFuture<?>) responder.get();
      }

      @Override
      public <T> CompletableFuture<java.net.http.HttpResponse<T>> sendAsync(
          java.net.http.HttpRequest request,
          java.net.http.HttpResponse.BodyHandler<T> responseBodyHandler,
          java.net.http.HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
        throw new UnsupportedOperationException();
      }
    };
  }
}
