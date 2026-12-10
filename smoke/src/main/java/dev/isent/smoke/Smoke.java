package dev.isent.smoke;

import dev.isent.IsentClient;
import dev.isent.IsentException;
import dev.isent.RequestOptions;
import dev.isent.models.EmailDetail;
import dev.isent.models.SendEmailParams;
import dev.isent.models.SendEmailResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The live smoke test: sends one email with an is_test_ key and reads it back, with this SDK.
 *
 * <pre>
 * export ISENT_API_KEY=is_test_... ISENT_SMOKE_FROM="Smoke &lt;smoke@your-verified-domain&gt;"
 * ./gradlew :smoke:run
 * </pre>
 *
 * <p>Sends one email, replays the send with the same Idempotency-Key, then reads the email back.
 * Exits non-zero on any failure; skips (exit 0) when ISENT_API_KEY is not set. Only is_test_ keys
 * are accepted. ISENT_BASE_URL points it at another API; with ISENT_SMOKE_MOCK=1 (a mock such as
 * Prism, which answers with example data) it checks only that every call succeeds.
 */
public final class Smoke {
  private Smoke() {}

  /**
   * Runs the smoke test.
   *
   * @param args unused
   */
  public static void main(String[] args) {
    try {
      String key = env("ISENT_API_KEY");
      if (key.isEmpty()) {
        System.out.println("smoke: ISENT_API_KEY is not set; skipping the live smoke test.");
        return;
      }
      if (!key.startsWith("is_test_")) {
        fail("ISENT_API_KEY must be an is_test_ key; the smoke test never uses live keys.");
      }
      String from = env("ISENT_SMOKE_FROM");
      if (from.isEmpty()) {
        fail(
            "ISENT_SMOKE_FROM is not set: a sender on a verified domain, e.g. Smoke"
                + " <smoke@mail.example.com>.");
      }
      String to = env("ISENT_SMOKE_TO").isEmpty() ? from : env("ISENT_SMOKE_TO");
      boolean mock = "1".equals(env("ISENT_SMOKE_MOCK"));

      IsentClient client = IsentClient.builder().apiKey(key).build();
      String stamp = Instant.now().toString();
      String subject = "isent SDK smoke " + stamp;
      SendEmailParams params =
          SendEmailParams.builder()
              .from(from)
              .to(to)
              .subject(subject)
              .text("Sent by the isent Java SDK smoke test at " + stamp + ".")
              .tag("source", "sdk-smoke")
              .build();
      RequestOptions options =
          RequestOptions.builder().idempotencyKey("smoke-java-" + stamp).build();

      SendEmailResponse sent = client.emails().send(params, options);
      if (sent.id().isEmpty()) {
        fail("emails.send returned no id.");
      }
      System.out.println("smoke: sent email");

      SendEmailResponse replay = client.emails().send(params, options);
      if (!mock && !replay.id().equals(sent.id())) {
        fail("the replay returned a different email id.");
      }
      boolean replayed = replay.responseInfo().map(info -> info.idempotentReplayed()).orElse(false);
      if (!mock && !replayed) {
        fail("the replay did not answer idempotent-replayed: true.");
      }
      System.out.println("smoke: replay returned the same email");

      EmailDetail email = null;
      for (int attempt = 0; email == null; attempt++) {
        try {
          email = client.emails().get(sent.id());
        } catch (IsentException e) {
          if (!"not_found".equals(e.name()) || attempt >= 9) {
            throw e;
          }
          Thread.sleep(1_000);
        }
      }
      if (!mock && !email.id().equals(sent.id())) {
        fail("emails.get returned a different email id.");
      }
      if (!mock && !email.subject().equals(subject)) {
        fail("emails.get returned a different subject.");
      }
      if (!mock && !hasExpectedRecipient(email.to(), to)) {
        fail("emails.get did not include the expected recipient.");
      }
      System.out.println("smoke: read back email");
      System.out.println("smoke: ok");
    } catch (SmokeFailure e) {
      System.err.println("smoke: FAIL " + e.getMessage());
      System.exit(1);
    } catch (Throwable t) {
      System.err.println("smoke: FAIL smoke API call failed.");
      System.exit(1);
    }
  }

  static boolean hasExpectedRecipient(java.util.List<String> recipients, String to) {
    if (to == null) {
      return false;
    }
    String expectedMailbox = extractMailbox(to);
    if (expectedMailbox.isEmpty() || recipients == null || recipients.isEmpty()) {
      return false;
    }
    boolean matched = false;
    for (String addr : recipients) {
      if (addr == null) {
        return false;
      }
      String parsed = extractMailbox(addr);
      if (parsed.isEmpty()) {
        return false;
      }
      if (parsed.equals(expectedMailbox)) {
        matched = true;
      }
    }
    return matched;
  }

  private static boolean isAtext(char ch) {
    return (ch >= 'A' && ch <= 'Z')
        || (ch >= 'a' && ch <= 'z')
        || (ch >= '0' && ch <= '9')
        || "!#$%&'*+/=?^_`{|}~-".indexOf(ch) >= 0;
  }

  private static List<String> splitOnDot(String value) {
    List<String> parts = new ArrayList<>();
    int start = 0;
    while (true) {
      int dot = value.indexOf('.', start);
      if (dot < 0) {
        parts.add(value.substring(start));
        return parts;
      }
      parts.add(value.substring(start, dot));
      start = dot + 1;
    }
  }

  private static boolean isValidDomain(String domain) {
    if (domain.isEmpty() || domain.startsWith(".") || domain.endsWith(".")) {
      return false;
    }
    for (String label : splitOnDot(domain)) {
      if (label.isEmpty() || label.startsWith("-") || label.endsWith("-")) {
        return false;
      }
      for (int i = 0; i < label.length(); i++) {
        char c = label.charAt(i);
        boolean alnum =
            (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-';
        if (!alnum) {
          return false;
        }
      }
    }
    return true;
  }

  private static String trimAsciiWs(String value) {
    int start = 0;
    int end = value.length();
    while (start < end && (value.charAt(start) == ' ' || value.charAt(start) == '\t')) {
      start++;
    }
    while (end > start && (value.charAt(end - 1) == ' ' || value.charAt(end - 1) == '\t')) {
      end--;
    }
    return value.substring(start, end);
  }

  private static String stripMailboxComments(String raw) {
    int depth = 0;
    boolean inQuotes = false;
    boolean inLiteral = false;
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < raw.length(); i++) {
      char ch = raw.charAt(i);
      if (depth > 0) {
        if (ch == '\\') {
          if (i + 1 >= raw.length()) {
            return null;
          }
          i++;
        } else if (ch == '(') {
          depth++;
        } else if (ch == ')') {
          depth--;
          if (depth == 0) {
            out.append(' ');
          }
        }
      } else if (inQuotes) {
        out.append(ch);
        if (ch == '\\') {
          if (i + 1 >= raw.length()) {
            return null;
          }
          out.append(raw.charAt(++i));
        } else if (ch == '"') {
          inQuotes = false;
        }
      } else if (inLiteral) {
        if (ch == '[') {
          return null;
        }
        out.append(ch);
        if (ch == '\\') {
          if (i + 1 >= raw.length()) {
            return null;
          }
          out.append(raw.charAt(++i));
        } else if (ch == ']') {
          inLiteral = false;
        }
      } else if (ch == '(') {
        depth = 1;
      } else if (ch == ')' || ch == ']') {
        return null;
      } else {
        if (ch == '"') {
          inQuotes = true;
        } else if (ch == '[') {
          inLiteral = true;
        }
        out.append(ch);
      }
    }
    if (depth != 0 || inQuotes || inLiteral) {
      return null;
    }
    return trimAsciiWs(out.toString());
  }

  private static String unfoldMailboxFws(String raw) {
    if (raw == null || raw.isEmpty()) {
      return null;
    }
    StringBuilder out = new StringBuilder();
    boolean escaped = false;
    for (int i = 0; i < raw.length(); i++) {
      char ch = raw.charAt(i);
      if (ch == '\r') {
        if (escaped
            || i + 2 >= raw.length()
            || raw.charAt(i + 1) != '\n'
            || (raw.charAt(i + 2) != ' ' && raw.charAt(i + 2) != '\t')) {
          return null;
        }
        i++;
        continue;
      }
      if (ch == '\n' || (ch < 0x20 && ch != '\t') || ch >= 0x7f) {
        return null;
      }
      out.append(ch);
      escaped = !escaped && ch == '\\';
    }
    return out.toString();
  }

  private static String normalizeDomain(String domain) {
    if (domain.length() >= 3 && domain.startsWith("[") && domain.endsWith("]")) {
      StringBuilder sb = new StringBuilder();
      for (int i = 1; i < domain.length() - 1; i++) {
        char ch = domain.charAt(i);
        if (ch == '[' || ch == ']') {
          return null;
        }
        if (ch == '\\') {
          if (i + 1 >= domain.length() - 1) {
            return null;
          }
          char esc = domain.charAt(++i);
          if (esc != '\t' && (esc < 0x20 || esc > 0x7e)) {
            return null;
          }
          if (esc == ' ' || esc == '\t' || esc == '[' || esc == ']' || esc == '\\') {
            sb.append('\\');
          }
          sb.append(esc);
        } else if (ch != ' ' && ch != '\t') {
          if (ch < 0x21 || ch > 0x7e) {
            return null;
          }
          sb.append(ch);
        }
      }
      return sb.length() == 0 ? null : "[" + sb + "]";
    }
    StringBuilder compact = new StringBuilder();
    for (String rawLabel : splitOnDot(domain)) {
      String label = trimAsciiWs(rawLabel);
      if (label.isEmpty()) {
        return null;
      }
      if (compact.length() > 0) {
        compact.append('.');
      }
      compact.append(label);
    }
    String compactDomain = compact.toString();
    return isValidDomain(compactDomain) ? compactDomain : null;
  }

  private static String stripObsRoute(String angleInner) {
    int i = 0;
    while (i < angleInner.length()
        && (angleInner.charAt(i) == ' '
            || angleInner.charAt(i) == '\t'
            || angleInner.charAt(i) == ',')) {
      i++;
    }
    if (i >= angleInner.length() || angleInner.charAt(i) != '@') {
      return angleInner;
    }
    boolean inQuotes = false;
    boolean inLit = false;
    int colonIdx = -1;
    for (int j = i; j < angleInner.length(); j++) {
      char ch = angleInner.charAt(j);
      if (inQuotes) {
        if (ch == '\\') {
          j++;
        } else if (ch == '"') {
          inQuotes = false;
        }
      } else if (inLit) {
        if (ch == '\\') {
          j++;
        } else if (ch == ']') {
          inLit = false;
        }
      } else if (ch == '"') {
        inQuotes = true;
      } else if (ch == '[') {
        inLit = true;
      } else if (ch == ':') {
        colonIdx = j;
        break;
      }
    }
    if (colonIdx < 0) {
      return "";
    }
    String routeBody = angleInner.substring(0, colonIdx);
    java.util.List<String> hops = new java.util.ArrayList<>();
    int start = 0;
    inLit = false;
    for (int k = 0; k < routeBody.length(); k++) {
      char ch = routeBody.charAt(k);
      if (inLit) {
        if (ch == '\\') {
          k++;
        } else if (ch == ']') {
          inLit = false;
        }
      } else if (ch == '[') {
        inLit = true;
      } else if (ch == ',') {
        hops.add(routeBody.substring(start, k));
        start = k + 1;
      }
    }
    if (inLit) {
      return "";
    }
    hops.add(routeBody.substring(start));
    boolean sawHop = false;
    for (String rawHop : hops) {
      String hop = trimAsciiWs(rawHop);
      if (hop.isEmpty()) {
        continue;
      }
      if (!hop.startsWith("@") || normalizeDomain(trimAsciiWs(hop.substring(1))) == null) {
        return "";
      }
      sawHop = true;
    }
    return sawHop ? angleInner.substring(colonIdx + 1) : "";
  }

  static String extractMailbox(String raw) {
    String unfolded = unfoldMailboxFws(raw);
    if (unfolded == null) {
      return "";
    }
    String trimmed = stripMailboxComments(unfolded);
    if (trimmed == null || trimmed.isEmpty()) {
      return "";
    }
    boolean inQuotes = false;
    boolean inLiteral = false;
    int openIdx = -1;
    int openCount = 0;
    int closeIdx = -1;
    int closeCount = 0;
    for (int i = 0; i < trimmed.length(); i++) {
      char ch = trimmed.charAt(i);
      if (inQuotes) {
        if (ch == '\\') {
          i++;
        } else if (ch == '"') {
          inQuotes = false;
        }
        continue;
      }
      if (inLiteral) {
        if (ch == '\\') {
          i++;
        } else if (ch == ']') {
          inLiteral = false;
        }
        continue;
      }
      if (ch == '"') {
        inQuotes = true;
      } else if (ch == '[') {
        inLiteral = true;
      } else if (ch == ';' || (ch == ',' && openCount <= closeCount)) {
        return "";
      } else if (ch == '<') {
        openIdx = i;
        openCount++;
      } else if (ch == '>') {
        closeIdx = i;
        closeCount++;
      }
    }
    String addrSpec = trimmed;
    if (openCount == 1
        && closeCount == 1
        && closeIdx == trimmed.length() - 1
        && openIdx < closeIdx - 1) {
      String display = trimAsciiWs(trimmed.substring(0, openIdx));
      if (!display.isEmpty()) {
        boolean q = false;
        boolean sawWord = false;
        for (int i = 0; i < display.length(); i++) {
          char ch = display.charAt(i);
          if (q) {
            if (ch == '\\') {
              i++;
            } else if (ch == '"') {
              q = false;
            }
          } else if (ch == '"') {
            q = true;
            sawWord = true;
          } else if (isAtext(ch)) {
            sawWord = true;
          } else if (ch == '.') {
            if (!sawWord) {
              return "";
            }
          } else if (ch != ' ' && ch != '\t') {
            return "";
          }
        }
        if (!sawWord) {
          return "";
        }
      }
      addrSpec = stripObsRoute(trimmed.substring(openIdx + 1, closeIdx));
    } else if (openCount != 0 || closeCount != 0) {
      return "";
    }
    int atIdx = -1;
    int atCount = 0;
    boolean q = false;
    boolean lit = false;
    for (int i = 0; i < addrSpec.length(); i++) {
      char ch = addrSpec.charAt(i);
      if (q) {
        if (ch == '\\') {
          i++;
        } else if (ch == '"') {
          q = false;
        }
      } else if (lit) {
        if (ch == '\\') {
          i++;
        } else if (ch == ']') {
          lit = false;
        }
      } else if (ch == '"') {
        q = true;
      } else if (ch == '[') {
        lit = true;
      } else if (ch == ',' || ch == ';') {
        return "";
      } else if (ch == '@') {
        atIdx = i;
        atCount++;
      }
    }
    if (atCount != 1) {
      return "";
    }
    String local = trimAsciiWs(addrSpec.substring(0, atIdx));
    String domain = trimAsciiWs(addrSpec.substring(atIdx + 1));
    if (local.isEmpty() || domain.isEmpty()) {
      return "";
    }
    String domainVal = normalizeDomain(domain);
    if (domainVal == null) {
      return "";
    }
    String localVal = normalizeLocalPart(local);
    if (localVal == null) {
      return "";
    }
    return localVal.toLowerCase(Locale.ROOT) + "@" + domainVal.toLowerCase(Locale.ROOT);
  }

  private static String normalizeLocalPart(String local) {
    java.util.List<String> rawWords = new java.util.ArrayList<>();
    boolean inQuotes = false;
    int segStart = 0;
    for (int i = 0; i < local.length(); i++) {
      char ch = local.charAt(i);
      if (inQuotes) {
        if (ch == '\\') {
          if (i + 1 >= local.length()) {
            return null;
          }
          i++;
        } else if (ch == '"') {
          inQuotes = false;
        }
      } else if (ch == '"') {
        inQuotes = true;
      } else if (ch == '.') {
        rawWords.add(local.substring(segStart, i));
        segStart = i + 1;
      }
    }
    if (inQuotes) {
      return null;
    }
    rawWords.add(local.substring(segStart));
    StringBuilder out = new StringBuilder();
    for (int w = 0; w < rawWords.size(); w++) {
      String word = trimAsciiWs(rawWords.get(w));
      if (word.isEmpty()) {
        return null;
      }
      if (w > 0) {
        out.append('.');
      }
      if (word.length() >= 2 && word.startsWith("\"") && word.endsWith("\"")) {
        for (int i = 1; i < word.length() - 1; i++) {
          char ch = word.charAt(i);
          if (ch == '"') {
            return null;
          }
          if (ch == '\\') {
            if (i + 1 >= word.length() - 1) {
              return null;
            }
            out.append(word.charAt(++i));
          } else {
            out.append(ch);
          }
        }
      } else {
        for (int i = 0; i < word.length(); i++) {
          if (!isAtext(word.charAt(i))) {
            return null;
          }
        }
        out.append(word);
      }
    }
    return out.toString();
  }

  private static String env(String name) {
    String value = System.getenv(name);
    return value == null ? "" : value;
  }

  private static void fail(String message) {
    throw new SmokeFailure(message);
  }

  private static final class SmokeFailure extends RuntimeException {
    private static final long serialVersionUID = 1L;

    SmokeFailure(String message) {
      super(message);
    }
  }
}
