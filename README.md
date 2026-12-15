# isent for Java

The official Java SDK for the [isent](https://isent.dev) email API: every operation, typed models, retries,
idempotency, auto-pagination, attachments and webhook verification. Java 11 or later; its only dependency is
Jackson 2 (`jackson-databind` 2.15 or later; dates need no extra module). A Spring Boot 4 starter is included.

## Install

Gradle:

```kotlin
dependencies {
    implementation("dev.isent:isent:1.0.0")
    // or, in a Spring Boot 4 application:
    implementation("dev.isent:isent-spring-boot-starter:1.0.0")
}
```

Maven:

```xml
<dependency>
  <groupId>dev.isent</groupId>
  <artifactId>isent</artifactId>
  <version>1.0.0</version>
</dependency>
```

## Quickstart

```java
import dev.isent.IsentClient;
import dev.isent.models.SendEmailParams;
import dev.isent.models.SendEmailResponse;

public class Main {
  public static void main(String[] args) {
    IsentClient client = IsentClient.builder().apiKey("is_live_...").build(); // or IsentClient.create() with ISENT_API_KEY

    SendEmailResponse sent = client.emails().send(SendEmailParams.builder()
        .from("Acme <hello@mail.acme.com>")
        .to("amira@example.com")
        .subject("Welcome to Acme")
        .html("<p>Welcome!</p>")
        .build());

    System.out.println(sent.id());
  }
}
```

The client is thread-safe and holds a connection pool: create one and share it.

### Configuration

| Builder method | Default | |
|---|---|---|
| `apiKey(String)` | `ISENT_API_KEY` | `is_live_...` or `is_test_...`. Without one, `build()` throws `missing_api_key`. |
| `baseUrl(String)` | `ISENT_BASE_URL`, else `https://api.isent.dev/v1` | |
| `timeout(Duration)` | 30 s | Per attempt, connecting included. |
| `maxRetries(int)` | 2 | Retries after the first attempt. |
| `header(name, value)`, `headers(Map)` | | Sent with every request. |
| `httpClient(HttpClient)` | one per client | Your own `java.net.http.HttpClient`, for a proxy, an executor or TLS settings. It must not follow redirects (`Redirect.NEVER`, the default); one that does is refused. |

Every operation also takes a `RequestOptions` as its last argument, for one call:

```java
client.domains().list(RequestOptions.builder()
    .timeout(Duration.ofSeconds(5))
    .maxRetries(0)
    .header("X-Trace", traceId)
    .build());
```

### Resources

`client.emails()`, `receivedEmails()` (and `receivedEmails().attachments()`), `domains()`, `apiKeys()`, `contacts()`
(and `contacts().topics()`), `segments()` (and `segments().contacts()`), `topics()`, `broadcasts()`, `templates()`,
`events()`, `webhooks()` (and
`webhooks().deliveries()`) and `suppressions()`: one method per operation of the API (`emails.send` is
`emails().send(...)`, `webhooks.rotateSecret` is `webhooks().rotateSecret(id)`).

Request parameters are immutable and built with builders (`CreateContactParams.builder()...build()`); responses are
immutable models with `Optional` for values that can be absent. Free-form maps (contact `properties`, email
`headers`, template variables, segment `filter`, event `payload`) keep their keys exactly as given.

### Clearing a value

A field you never set is not sent. A field you set is sent as given, even when empty, and fields the API accepts as
`null` take `null` to clear them:

```java
client.templates().update("welcome", UpdateTemplateParams.builder()
    .html("")              // sent as "": the template becomes text only
    .replyTo(null)         // sent as null: the default Reply-To is removed
    .previewText(null)     // sent as null: the preview text is removed
    .variables(List.of())  // sent as []: every variable is removed
    .build());             // the name, subject and the rest are left as they are
```

### Async

`client.async()` has the same operations returning `CompletableFuture`; a failure completes it with an
`IsentException`. Cancelling the future stops the call, its retries and its attachment downloads.

```java
client.async().emails().send(params)
    .thenAccept(sent -> log.info("sent {}", sent.id()));
```

## Results and response headers

Every result carries the HTTP answer it came from:

```java
SendEmailResponse sent = client.emails().send(params);
ResponseInfo info = sent.responseInfo().orElseThrow();
info.statusCode();          // 200
info.idempotentReplayed();  // true when this was a replay of an earlier send
info.rateLimitRemaining();  // OptionalLong
info.requestId();           // Optional<String>, for support
info.header("ratelimit-reset");
```

## Errors

Every failure is an unchecked `IsentException`:

```java
try {
  client.domains().get("dom_missing");
} catch (IsentException e) {
  e.name();        // "not_found": the API's error name, kept as sent (names this version does not know too)
  e.errorName();   // ErrorName.NOT_FOUND, or ErrorName.UNRECOGNIZED
  e.getMessage();  // for people
  e.statusCode();  // OptionalInt, the HTTP status
  e.requestId();   // x-request-id (or x-vercel-id)
  e.headers();     // the response headers
}
```

Names raised by the SDK itself: `missing_api_key`, `network_error`, `timeout`, `aborted` (the calling thread was
interrupted), `invalid_attachment` and `unknown_error` (an answer that is not the API's). The client never follows a
redirect (the API key would go along): a 3xx answer is an error with that status, and an `HttpClient` of your own that
follows redirects is refused with `IllegalArgumentException`.

An id that is empty, `.` or `..` throws `IllegalArgumentException` and nothing is sent: once the URL is normalised it
would reach another endpoint.

## Retries and timeouts

GET requests, and POSTs carrying an Idempotency-Key, are retried up to `maxRetries` times on 429, on 5xx except 501,
and on network errors and timeouts. A `retry-after` header (seconds or an HTTP date in any of the three forms of RFC 9110, always read as
GMT) is honoured; when it asks for
more than 60 seconds the SDK does not wait and throws the error instead. Otherwise it waits with full jitter, from
0.5 s doubling up to 8 s. Each attempt has its own timeout.

## Idempotency

`emails().send`, `emails().batch` and `events().send` get an `Idempotency-Key` (a UUID v7) automatically, and their
retries reuse it, so a retried send is never delivered twice. Pass your own to make a send safe to repeat across
processes:

```java
client.emails().send(params, RequestOptions.builder().idempotencyKey("order-42-welcome").build());
```

A blank key counts as none. An `Idempotency-Key` set on the client with `header(...)` is never sent, on any
operation (a fixed key would make every later send a replay of the first): only a per-call key or header replaces
the generated one, and the key is sent once. No other operation gets a key.

## Pagination

`list` returns one `Page` (`data()`, `hasMore()`). `iterate` walks every page lazily, fetching the next one only
when you reach it:

```java
for (Contact contact : client.contacts().iterate(ListContactsParams.builder().segmentId("seg_1").build())) {
  System.out.println(contact.email());
}

List<Email> recent = client.emails().iterate().stream().limit(500).collect(Collectors.toList());

client.async().contacts().iterate().forEach(contact -> System.out.println(contact.email())); // CompletableFuture<Void>
```

## Simulate an email

Use a test-mode key without a domain restriction. The sandbox renders a preview and returns one unsigned example
event. It stores no message, sends no mail or webhook, and consumes no email quota.

```java
SandboxEmail example = testClient.emails().simulate(SimulateEmailParams.builder()
    .from("sender@example.com")
    .to("recipient@example.com")
    .subject("Welcome")
    .text("Thanks for signing up.")
    .event(SandboxEventType.DELIVERED)
    .build());
String subject = example.preview().subject();
Map<String, Object> data = example.event().data();
```

## Received mail

Reading inbound messages requires a live full-access API key. Filter with `recipient` (the envelope address),
`domainId` or `query` (sender, subject, or plain-text body). Both `list` and `iterate` support those filters.

```java
Page<ReceivedEmail> page = client.receivedEmails().list(
    ListReceivedEmailsParams.builder().recipient("support@example.com").limit(10).build());
for (ReceivedEmail summary : page.data()) {
  ReceivedEmailDetail message = client.receivedEmails().get(summary.id());
  for (ReceivedEmailAttachment file : message.attachments()) {
    if (file.available() && file.id().isPresent()) {
      AttachmentDownload download = client.receivedEmails().attachments()
          .download(message.id(), file.id().get());
      byte[] bytes = download.bytes();
    }
  }
}
```

Downloads are buffered in memory. Treat incoming HTML, file content and filenames as untrusted. A file can expire
between reading the message and downloading it, so handle `IsentException` as for other API calls.

## Attachments

```java
SendEmailParams.builder()
    .to("amira@example.com")
    .subject("Your invoice")
    .text("Attached.")
    .attachment(Attachment.fromPath(Path.of("invoice.pdf")))
    .attachment(Attachment.fromBytes("report.csv", bytes).withContentType("text/csv"))
    .attachment(Attachment.fromStream("export.json", inputStream))
    .attachment(Attachment.fromUrl("https://files.acme.com/terms.pdf"))
    .attachment(Attachment.fromBase64("logo.png", base64))
    .build();
```

For inline images, give each attachment a unique bare ID of 1 to 78 characters, such as `logo` or
`logo@example.com`. Omit angle brackets and use the `cid:` prefix only in the HTML. The API validates the ID.
Sent attachment metadata exposes it through `contentId()`, which is empty for ordinary attachments.

```java
SendEmailParams.builder()
    .from("sender@example.com")
    .to("amira@example.com")
    .subject("Welcome")
    .html("<img src='cid:logo' alt='Logo'>")
    .attachment(Attachment.fromPath(Path.of("logo.png")).withContentType("image/png").withContentId("logo"))
    .build();
```

Files, streams and URLs are read when the email is sent, within the call's timeout and cancellation, and sent
base64-encoded. A URL download follows up to 10 redirects, each checked before it is requested: to http or https only,
never from https to http. A file that cannot be read, a URL that does not answer 2xx, a redirect that breaks those rules
or a download over 3 MB, the API's limit for the attachments of one email, is an `invalid_attachment` error, and
nothing is sent. Batches (`emails().batch`, which takes `BatchEmailParams`) carry no attachments and no scheduling: the
API refuses both there.

## Webhooks

isent signs webhooks with [Standard Webhooks](https://www.standardwebhooks.com). `WebhookVerifier` checks the
signature (HMAC-SHA256, compared in constant time) and the timestamp (5 minutes either way) and returns the typed
event. Pass the raw body exactly as received.

```java
WebhookVerifier verifier = new WebhookVerifier(System.getenv("ISENT_WEBHOOK_SECRET")); // whsec_...

@PostMapping("/webhooks/isent")
ResponseEntity<Void> receive(@RequestBody String body, @RequestHeader HttpHeaders headers) {
  WebhookEvent event;
  try {
    event = verifier.verifyHeaders(body, headers::get); // looks up all values for each header
  } catch (WebhookVerificationException e) {
    return ResponseEntity.badRequest().build(); // e.reason(): INVALID_SIGNATURE, TIMESTAMP_TOO_OLD, ...
  }
  if (event instanceof EmailBouncedEvent) {
    EmailBouncedEvent bounced = (EmailBouncedEvent) event;
    suppress(bounced.data().to());
  }
  return ResponseEntity.noContent().build();
}
```

`verifyHeaders` takes the body as a string or bytes and a multi-value header lookup (`headers::get` with Spring's
`HttpHeaders`, `name -> Collections.list(request.getHeaders(name))` in a servlet); `verify` also accepts a `Map`.
Each of the 17 event types is a class (`EmailDeliveredEvent`, `ContactUpdatedEvent`, ...; their names are in
`WebhookEventTypes`); a type this version does not know arrives as `UnknownWebhookEvent` with its data as a map. To
test your endpoint, sign a payload with `WebhookVerifier.sign(secret, id, timestamp, payload)`.

## Spring Boot

For Spring Boot 4 (Java 17 or later). Add `dev.isent:isent-spring-boot-starter` and set the key:

```properties
isent.api-key=${ISENT_API_KEY}
# optional
isent.base-url=https://api.isent.dev/v1
isent.timeout=10s
isent.max-retries=2
isent.headers.X-App=shop
isent.webhook.signing-secret=${ISENT_WEBHOOK_SECRET}
isent.webhook.tolerance=5m
```

The starter provides an `IsentClient` and an `IsentAsyncClient` bean when an API key is configured (`isent.api-key`,
else `ISENT_API_KEY`), and a `WebhookVerifier` bean when `isent.webhook.signing-secret` is set (the controller above
can take it as a constructor argument). The two are independent: an app that only receives webhooks sets only the
signing secret. Each bean backs off when you declare your own; an `IsentClientCustomizer` bean adjusts the builder (an
`HttpClient` with a proxy, for example). Without a key there is no client bean, and Spring's start-up report says
which property to set when something needs one.

Jackson: Spring Boot 4 uses Jackson 3 (`tools.jackson`), while the SDK uses Jackson 2 (`com.fasterxml.jackson`,
2.15 or later) with its own `ObjectMapper`. The two have different packages and live side by side; the SDK never
reads or changes Spring's `JsonMapper`, and the starter adds no Jackson module of its own.

```java
@Service
class Onboarding {
  private final IsentClient isent;

  Onboarding(IsentClient isent) {
    this.isent = isent;
  }

  void welcome(String email) {
    isent.emails().send(SendEmailParams.builder()
        .from("Acme <hello@mail.acme.com>")
        .to(email)
        .template(TemplateRef.of("welcome", Map.of("first_name", "Amira")))
        .build());
  }
}
```

## Development

Java is not needed on your machine: the build runs in Docker.

```sh
docker run --rm -v "$PWD":/repo -w /repo eclipse-temurin:21-jdk ./gradlew build
docker run --rm -v "$PWD":/repo -w /repo eclipse-temurin:11-jdk ./gradlew :isent:build
```

On Java 21 `build` runs Spotless (google-java-format), Error Prone, javadoc with doclint, the unit tests with JaCoCo
gates and the Spring Boot starter's tests; on Java 11 it builds and tests the SDK (lint and the starter need 17+).
`./gradlew spotlessApply` formats the code.

The contract suite runs every scenario of `tests/contract/scenarios.json` against a Prism mock of the spec:

```sh
./tests/contract/prism/node_modules/.bin/prism mock -p 4010 openapi/isent.openapi.json &
ISENT_CONTRACT_URL=http://127.0.0.1:4010 ./gradlew :isent:contractTest
```

Add `-PjacksonVersion=2.15.4` to run the unit and contract tests on the oldest supported Jackson, as CI does.

## License

MIT
