package dev.isent;

import com.fasterxml.jackson.annotation.JsonValue;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A file to attach to an email: bytes, base64 text, a file, a stream or a URL. The content goes on
 * the wire as base64. Files, streams and URLs are read when the email is sent, within the call's
 * timeout; a failure is an {@link IsentException} named {@code invalid_attachment} ({@code timeout}
 * when reading takes too long).
 *
 * <pre>{@code
 * Attachment.fromPath(Path.of("invoice.pdf"))
 * Attachment.fromBytes("report.csv", bytes).withContentType("text/csv")
 * Attachment.fromUrl("https://acme.com/terms.pdf")
 * }</pre>
 */
@SuppressWarnings("FutureReturnValueIgnored")
public final class Attachment {
  private enum Kind {
    CONTENT,
    PATH,
    STREAM,
    URL
  }

  /**
   * The most a URL attachment may hold, in bytes: the API's limit for all the attachments of one
   * email (3 MB). A download stops reading past it.
   */
  static final long MAX_DOWNLOAD_BYTES = 3L * 1024 * 1024;

  /** The most redirects a download follows. */
  static final int MAX_REDIRECTS = 10;

  /** The answers that redirect a download, when they name a {@code Location}. */
  private static final java.util.Set<Integer> REDIRECT_STATUSES =
      java.util.Set.of(301, 302, 303, 307, 308);

  private static final class DaemonPool {
    static final ExecutorService EXECUTOR =
        Executors.newCachedThreadPool(task -> {
          Thread thread = new Thread(task, "isent-attachment-reader");
          thread.setDaemon(true);
          return thread;
        });
  }

  private final Kind kind;
  private final String filename;
  private final String contentType;
  private final String contentId;
  private final String content;
  private final Path path;
  private final InputStream stream;
  private final URI url;
  private final boolean urlDerivedFilename;

  private Attachment(
      Kind kind,
      String filename,
      String contentType,
      String content,
      Path path,
      InputStream stream,
      URI url) {
    this(kind, filename, contentType, content, path, stream, url, false, null);
  }

  private Attachment(
      Kind kind,
      String filename,
      String contentType,
      String content,
      Path path,
      InputStream stream,
      URI url,
      boolean urlDerivedFilename,
      String contentId) {
    this.kind = kind;
    this.filename = filename;
    this.contentType = contentType;
    this.contentId = contentId;
    this.content = content;
    this.path = path;
    this.stream = stream;
    this.url = url;
    this.urlDerivedFilename = urlDerivedFilename;
  }

  /**
   * An attachment from bytes.
   *
   * @param filename the file name the recipient sees
   * @param content the bytes
   * @return the attachment
   */
  public static Attachment fromBytes(String filename, byte[] content) {
    Objects.requireNonNull(content, "content");
    return new Attachment(
        Kind.CONTENT,
        requireFilename(filename),
        null,
        Base64.getEncoder().encodeToString(content),
        null,
        null,
        null);
  }

  /**
   * An attachment whose content is already base64.
   *
   * @param filename the file name the recipient sees
   * @param base64 the content, base64-encoded
   * @return the attachment
   * @throws IsentException {@code invalid_attachment} when the content is not base64
   */
  public static Attachment fromBase64(String filename, String base64) {
    Objects.requireNonNull(base64, "base64");
    try {
      Base64.getDecoder().decode(base64);
    } catch (IllegalArgumentException e) {
      throw invalid("The content of " + filename + " is not base64.", e);
    }
    return new Attachment(Kind.CONTENT, requireFilename(filename), null, base64, null, null, null);
  }

  /**
   * An attachment read from a file when the email is sent. The file name defaults to the file's.
   *
   * @param path the file
   * @return the attachment
   */
  public static Attachment fromPath(Path path) {
    Objects.requireNonNull(path, "path");
    Path name = path.getFileName();
    return new Attachment(
        Kind.PATH, name == null ? null : name.toString(), null, null, path, null, null);
  }

  /**
   * An attachment read from a stream when the email is sent (once: send it again with a new
   * stream). The stream is closed after reading, and when reading times out or the call is
   * cancelled.
   *
   * @param filename the file name the recipient sees
   * @param stream the stream
   * @return the attachment
   */
  public static Attachment fromStream(String filename, InputStream stream) {
    Objects.requireNonNull(stream, "stream");
    return new Attachment(Kind.STREAM, requireFilename(filename), null, null, null, stream, null);
  }

  /**
   * An attachment downloaded when the email is sent, within the call's timeout. The file name
   * defaults to the URL's last path segment, the content type to the response's. Up to 10 redirects
   * are followed, each checked before it is requested: to http or https only, never from https to
   * http. A download over 3 MB, the API's limit, fails.
   *
   * @param url an absolute http or https URL
   * @return the attachment
   * @throws IsentException {@code invalid_attachment} when the URL is not absolute
   */
  public static Attachment fromUrl(String url) {
    Objects.requireNonNull(url, "url");
    URI uri;
    try {
      uri = new URI(url);
    } catch (java.net.URISyntaxException e) {
      throw invalid("The attachment URL " + shownRawUrl(url) + " is not a valid URL.", null);
    }
    return fromUrl(uri);
  }

  /**
   * An attachment downloaded when the email is sent, within the call's timeout.
   *
   * @param url an absolute http or https URL
   * @return the attachment
   * @throws IsentException {@code invalid_attachment} when the URL is not absolute http or https
   */
  public static Attachment fromUrl(URI url) {
    Objects.requireNonNull(url, "url");
    String scheme = url.getScheme();
    if (!url.isAbsolute()
        || url.getHost() == null
        || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
      throw invalid(
          "The attachment URL " + shownUrl(url) + " is not an absolute http or https URL.", null);
    }
    String derived = urlFilename(url);
    return new Attachment(Kind.URL, derived, null, null, null, null, url, derived != null, null);
  }

  /**
   * The same attachment with another file name.
   *
   * @param filename the file name the recipient sees
   * @return a new attachment
   */
  public Attachment withFilename(String filename) {
    return new Attachment(
        kind, requireFilename(filename), contentType, content, path, stream, url, false, contentId);
  }

  /**
   * The same attachment with a MIME type, such as {@code application/pdf}.
   *
   * @param contentType the MIME type
   * @return a new attachment
   */
  public Attachment withContentType(String contentType) {
    return new Attachment(
        kind, filename, contentType, content, path, stream, url, urlDerivedFilename, contentId);
  }

  /**
   * Mark this attachment for inline use in HTML, for example {@code src="cid:logo"}. Use a bare ID
   * such as {@code logo} or {@code logo@example.com}, without angle brackets or {@code cid:}. The
   * API requires IDs of 1 to 78 characters, unique within the email.
   *
   * @param contentId the inline content ID, or null to remove it
   * @return a new attachment
   */
  public Attachment withContentId(String contentId) {
    return new Attachment(
        kind, filename, contentType, content, path, stream, url, urlDerivedFilename, contentId);
  }

  /**
   * The file name, when known before sending.
   *
   * @return the file name, or empty
   */
  public Optional<String> filename() {
    return Optional.ofNullable(filename);
  }

  /**
   * The MIME type, when set.
   *
   * @return the MIME type, or empty
   */
  public Optional<String> contentType() {
    return Optional.ofNullable(contentType);
  }

  /** The bare inline content ID, if set. */
  public Optional<String> contentId() {
    return Optional.ofNullable(contentId);
  }

  /**
   * The base64 content, when it is in memory (bytes and base64 attachments).
   *
   * @return the content, or empty for files, streams and URLs not read yet
   */
  public Optional<String> content() {
    return Optional.ofNullable(content);
  }

  @JsonValue
  Map<String, Object> wire() {
    if (kind != Kind.CONTENT) {
      throw new IllegalStateException("The attachment " + describe() + " was not read yet.");
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("filename", filename);
    out.put("content", content);
    if (contentType != null) {
      out.put("content_type", contentType);
    }
    if (contentId != null) {
      out.put("content_id", contentId);
    }
    return out;
  }

  /** Every attachment read, in order; cancelling the result cancels the reads. */
  static CompletableFuture<List<Attachment>> resolveAll(
      List<Attachment> attachments, HttpClient http, Duration timeout) {
    List<CompletableFuture<Attachment>> reads = new ArrayList<>();
    for (Attachment attachment : attachments) {
      reads.add(attachment.resolve(http, timeout));
    }
    CompletableFuture<List<Attachment>> all =
        CompletableFuture.allOf(reads.toArray(new CompletableFuture<?>[0]))
            .thenApply(done -> {
              List<Attachment> out = new ArrayList<>();
              reads.forEach(read -> out.add(read.join()));
              return out;
            });
    all.whenComplete((value, error) -> {
      if (error != null) {
        reads.forEach(read -> read.cancel(true));
      }
    });
    return all;
  }

  CompletableFuture<Attachment> resolve(HttpClient http, Duration timeout) {
    switch (kind) {
      case CONTENT:
        return CompletableFuture.completedFuture(this);
      case PATH:
        return read(() -> readPath(), timeout, null);
      case STREAM:
        return read(() -> readStream(), timeout, stream);
      default:
        return download(http, timeout);
    }
  }

  private interface Reader {
    byte[] read() throws IOException;
  }

  private CompletableFuture<Attachment> read(Reader reader, Duration timeout, InputStream toClose) {
    CompletableFuture<byte[]> bytes =
        CompletableFuture.supplyAsync(
            () -> {
              try {
                return reader.read();
              } catch (IOException e) {
                throw new UncheckedIOException(e);
              }
            },
            DaemonPool.EXECUTOR);
    CompletableFuture<Attachment> result = new CompletableFuture<>();
    bytes.whenComplete((value, error) -> {
      // Any failure, the conversion's included, must reach result: an exception thrown here would
      // only fail the future whenComplete returns, which nobody holds.
      try {
        if (error == null) {
          result.complete(withContent(value, null));
        } else {
          result.completeExceptionally(readError(unwrap(error), timeout));
        }
      } catch (RuntimeException e) {
        result.completeExceptionally(readError(unwrap(e), timeout));
      }
    });
    expireAfter(
        result,
        timeout,
        () ->
            new IsentException(
                "timeout",
                "Reading the attachment "
                    + describe()
                    + " took over "
                    + timeout.toMillis()
                    + " ms."));
    result.whenComplete((value, error) -> {
      if (error != null) {
        bytes.cancel(true);
        closeQuietly(toClose);
      }
    });
    return result;
  }

  private byte[] readPath() throws IOException {
    return Files.readAllBytes(path);
  }

  private byte[] readStream() throws IOException {
    try (InputStream in = stream) {
      return in.readAllBytes();
    }
  }

  private CompletableFuture<Attachment> download(HttpClient http, Duration timeout) {
    CompletableFuture<Attachment> result = new CompletableFuture<>();
    AtomicReference<CompletableFuture<?>> current = new AtomicReference<>();
    // Trust only sanitized IsentExceptions minted inside THIS single download call (never local
    // file/stream errors or exceptions retained from another call and rethrown by a custom client).
    java.util.Set<IsentException> localErrors =
        java.util.Collections.synchronizedSet(
            java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()));
    fetch(http, url, 0, timeout, result, current, localErrors);
    expireAfter(
        result,
        timeout,
        () ->
            new IsentException(
                "timeout",
                "Downloading the attachment "
                    + shownUrl(url)
                    + " took over "
                    + timeout.toMillis()
                    + " ms."));
    result.whenComplete((value, error) -> {
      CompletableFuture<?> step = current.get();
      if (error != null && step != null) {
        step.cancel(true);
      }
    });
    return result;
  }

  /**
   * One request of a download. A redirect is followed here, not by the client (which follows none),
   * so each one is checked before it is requested: at most {@link #MAX_REDIRECTS}, to http or https
   * only, never from https to http.
   */
  private void fetch(
      HttpClient http,
      URI target,
      int redirects,
      Duration timeout,
      CompletableFuture<Attachment> result,
      AtomicReference<CompletableFuture<?>> current,
      java.util.Set<IsentException> localErrors) {
    if (result.isDone()) {
      return;
    }
    CompletableFuture<HttpResponse<byte[]>> exchange;
    try {
      HttpRequest request = HttpRequest.newBuilder(target).timeout(timeout).GET().build();
      exchange = http.sendAsync(request, info -> cappedBody(info, url, localErrors));
    } catch (Exception e) {
      result.completeExceptionally(downloadError(unwrap(e), timeout, localErrors));
      return;
    }
    current.set(exchange);
    if (result.isDone()) {
      exchange.cancel(true);
    }
    exchange.whenComplete((response, error) -> {
      // As in read(): every failure, the conversion's included, completes result.
      try {
        if (error != null) {
          result.completeExceptionally(downloadError(unwrap(error), timeout, localErrors));
          return;
        }
        int status = response.statusCode();
        if (status < 100 || status > 999) {
          result.completeExceptionally(
              localInvalid("Could not fetch the attachment " + shownUrl(url) + ".", localErrors));
          return;
        }
        Optional<String> location = response.headers().firstValue("location");
        if (REDIRECT_STATUSES.contains(status) && location.isPresent()) {
          URI next = redirectTarget(target, location.get(), redirects, localErrors);
          fetch(http, next, redirects + 1, timeout, result, current, localErrors);
        } else if (status < 200 || status >= 300) {
          result.completeExceptionally(
              localInvalid(
                  "Could not fetch the attachment " + shownUrl(url) + ": HTTP " + status + ".",
                  localErrors));
        } else {
          String type =
              response
                  .headers()
                  .firstValue("content-type")
                  .map(value -> value.split(";", 2)[0].trim())
                  .filter(value -> !value.isEmpty())
                  .orElse(null);
          result.complete(withDownloadedContent(response.body(), type, localErrors));
        }
      } catch (Exception e) {
        result.completeExceptionally(downloadError(unwrap(e), timeout, localErrors));
      }
    });
  }

  /** Where a redirect goes, checked before it is requested. */
  private URI redirectTarget(
      URI from, String location, int redirects, java.util.Set<IsentException> localErrors) {
    if (redirects >= MAX_REDIRECTS) {
      throw localInvalid(
          "Could not fetch the attachment " + shownUrl(url) + ": too many redirects.", localErrors);
    }
    URI next;
    try {
      next = from.resolve(location.trim());
    } catch (IllegalArgumentException e) {
      throw localInvalid(
          "Could not fetch the attachment " + shownUrl(url) + ": it redirects to an invalid URL.",
          localErrors);
    }
    if (downgraded(from, next)) {
      throw localInvalid(
          "Could not fetch the attachment "
              + shownUrl(url)
              + ": it redirects from "
              + from.getScheme()
              + " to "
              + next.getScheme()
              + ".",
          localErrors);
    }
    return next;
  }

  /** Whether a redirect goes to anything but http or https, or from https to http. */
  static boolean downgraded(URI from, URI to) {
    String scheme = to == null ? null : to.getScheme();
    if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
      return true;
    }
    return "https".equalsIgnoreCase(from.getScheme()) && !"https".equalsIgnoreCase(scheme);
  }

  /**
   * The body of a successful answer, up to {@link #MAX_DOWNLOAD_BYTES}; past that (or a larger
   * {@code Content-Length}) the download stops with {@code invalid_attachment}. Other answers'
   * bodies are not read.
   */
  private static HttpResponse.BodySubscriber<byte[]> cappedBody(
      HttpResponse.ResponseInfo info, URI url, java.util.Set<IsentException> localErrors) {
    boolean success = info.statusCode() >= 200 && info.statusCode() < 300;
    long declared = info.headers().firstValueAsLong("content-length").orElse(-1L);
    return new CappedBody(
        url, MAX_DOWNLOAD_BYTES, !success, success && declared > MAX_DOWNLOAD_BYTES, localErrors);
  }

  private static final class CappedBody implements HttpResponse.BodySubscriber<byte[]> {
    private final CompletableFuture<byte[]> body = new CompletableFuture<>();
    private final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    private final URI url;
    private final long limit;
    private final boolean skip;
    private final boolean tooLarge;
    private final java.util.Set<IsentException> localErrors;
    private Flow.Subscription subscription;

    CappedBody(
        URI url,
        long limit,
        boolean skip,
        boolean tooLarge,
        java.util.Set<IsentException> localErrors) {
      this.url = url;
      this.limit = limit;
      this.skip = skip;
      this.tooLarge = tooLarge;
      this.localErrors = localErrors;
    }

    @Override
    public CompletionStage<byte[]> getBody() {
      return body;
    }

    @Override
    public void onSubscribe(Flow.Subscription subscription) {
      this.subscription = subscription;
      if (skip) {
        subscription.cancel();
        body.complete(new byte[0]);
      } else if (tooLarge) {
        subscription.cancel();
        body.completeExceptionally(overLimit(url, localErrors));
      } else {
        subscription.request(Long.MAX_VALUE);
      }
    }

    @Override
    public void onNext(List<ByteBuffer> buffers) {
      if (body.isDone()) {
        return;
      }
      for (ByteBuffer buffer : buffers) {
        if (out.size() + (long) buffer.remaining() > limit) {
          subscription.cancel();
          body.completeExceptionally(overLimit(url, localErrors));
          return;
        }
        byte[] chunk = new byte[buffer.remaining()];
        buffer.get(chunk);
        out.write(chunk, 0, chunk.length);
      }
    }

    @Override
    public void onError(Throwable error) {
      body.completeExceptionally(error);
    }

    @Override
    public void onComplete() {
      body.complete(out.toByteArray());
    }
  }

  private static IsentException overLimit(URI url, java.util.Set<IsentException> localErrors) {
    return localInvalid(
        "The attachment "
            + shownUrl(url)
            + " is over 3 MB, the most the API accepts for the attachments of one email.",
        localErrors);
  }

  /** Fails {@code future} with {@code error} unless it completes within {@code timeout}. */
  private static void expireAfter(
      CompletableFuture<?> future,
      Duration timeout,
      java.util.function.Supplier<IsentException> error) {
    // The timer goes as soon as future completes, so a resolved payload is not held to the
    // deadline.
    Timers.expire(future, timeout.toMillis(), error);
  }

  private Attachment withContent(byte[] bytes, String fetchedType) {
    if (filename == null || filename.isEmpty()) {
      throw invalid(
          "The attachment " + describe() + " needs a filename: use withFilename(...).", null);
    }
    return new Attachment(
        Kind.CONTENT,
        filename,
        contentType != null ? contentType : fetchedType,
        Base64.getEncoder().encodeToString(bytes),
        null,
        null,
        null,
        urlDerivedFilename,
        contentId);
  }

  private Attachment withDownloadedContent(
      byte[] bytes, String fetchedType, java.util.Set<IsentException> localErrors) {
    if (filename == null || filename.isEmpty()) {
      throw localInvalid(
          "The attachment " + describe() + " needs a filename: use withFilename(...).",
          localErrors);
    }
    return new Attachment(
        Kind.CONTENT,
        filename,
        contentType != null ? contentType : fetchedType,
        Base64.getEncoder().encodeToString(bytes),
        null,
        null,
        null,
        urlDerivedFilename,
        contentId);
  }

  private RuntimeException readError(Throwable error, Duration timeout) {
    if (error instanceof IsentException || error instanceof CancellationException) {
      return (RuntimeException) error;
    }
    if (error instanceof TimeoutException) {
      return new IsentException(
          "timeout",
          "Reading the attachment " + describe() + " took over " + timeout.toMillis() + " ms.",
          error);
    }
    Throwable cause = error instanceof UncheckedIOException ? error.getCause() : error;
    return invalid(
        "Could not read the attachment " + describe() + ": " + cause.getMessage(), cause);
  }

  private RuntimeException downloadError(
      Throwable error, Duration timeout, java.util.Set<IsentException> localErrors) {
    if (error instanceof IsentException && localErrors.contains(error)) {
      return (IsentException) error;
    }
    // The body's own failure (over the size limit) can arrive wrapped by the HTTP client.
    java.util.Set<Throwable> seen =
        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    seen.add(error);
    Throwable current = error;
    for (int depth = 0; depth < 16; depth++) {
      final Throwable cause;
      try {
        cause = current.getCause();
      } catch (Throwable ignored) {
        break;
      }
      if (cause == null || !seen.add(cause)) {
        break;
      }
      if (cause instanceof IsentException && localErrors.contains(cause)) {
        return (IsentException) cause;
      }
      current = cause;
    }
    if (error instanceof TimeoutException || error instanceof java.net.http.HttpTimeoutException) {
      return new IsentException(
          "timeout",
          "Downloading the attachment "
              + shownUrl(url)
              + " took over "
              + timeout.toMillis()
              + " ms.",
          null);
    }
    return localInvalid("Could not fetch the attachment " + shownUrl(url) + ".", localErrors);
  }

  private String describe() {
    switch (kind) {
      case PATH:
        return path.toString();
      case URL:
        return shownUrl(url);
      default:
        if (urlDerivedFilename) {
          return "[from-url]";
        }
        return filename == null ? "(unnamed)" : filename;
    }
  }

  /**
   * Format a URI as origin-only (omitting userinfo, path, query string and fragment) so URL
   * credentials stay out of errors.
   */
  static String shownUrl(URI uri) {
    if (uri == null) {
      return "";
    }
    String scheme = uri.getScheme();
    String host = uri.getHost();
    if (scheme == null
        || host == null
        || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
      return "<invalid-url>";
    }
    int port = uri.getPort();
    return scheme.toLowerCase(java.util.Locale.ROOT)
        + "://"
        + host
        + (port == -1 ? "" : ":" + port);
  }

  private static String shownRawUrl(String raw) {
    if (raw == null || raw.isEmpty()) {
      return "";
    }
    try {
      return shownUrl(new URI(raw));
    } catch (java.net.URISyntaxException e) {
      return "<invalid-url>";
    }
  }

  private static Throwable unwrap(Throwable error) {
    java.util.Set<Throwable> seen =
        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    Throwable current = error;
    for (int depth = 0; depth < 16 && current instanceof CompletionException; depth++) {
      if (!seen.add(current)) {
        break;
      }
      final Throwable cause;
      try {
        cause = current.getCause();
      } catch (Throwable ignored) {
        break;
      }
      if (cause == null) {
        break;
      }
      current = cause;
    }
    return current;
  }

  private static void closeQuietly(InputStream in) {
    if (in == null) {
      return;
    }
    try {
      in.close();
    } catch (IOException ignored) {
      // Best effort: the read is abandoned anyway.
    }
  }

  private static String urlFilename(URI url) {
    String rawPath = url.getRawPath();
    if (rawPath == null) {
      return null;
    }
    String trimmed = rawPath.replaceAll("/+$", "");
    String segment = trimmed.substring(trimmed.lastIndexOf('/') + 1);
    if (segment.isEmpty()) {
      return null;
    }
    try {
      return URLDecoder.decode(segment.replace("+", "%2B"), StandardCharsets.UTF_8);
    } catch (IllegalArgumentException e) {
      return segment;
    }
  }

  private static String requireFilename(String filename) {
    if (filename == null || filename.isEmpty()) {
      throw invalid("An attachment needs a filename.", null);
    }
    return filename;
  }

  private static IsentException invalid(String message, Throwable cause) {
    return new IsentException("invalid_attachment", message, cause);
  }

  private static IsentException localInvalid(
      String message, java.util.Set<IsentException> localErrors) {
    IsentException err = new IsentException("invalid_attachment", message, null);
    localErrors.add(err);
    return err;
  }

  @Override
  public String toString() {
    return "Attachment{"
        + describe()
        + (contentType == null ? "" : ", " + contentType)
        + (content == null ? "" : ", " + content.length() + " base64 chars")
        + "}";
  }
}
