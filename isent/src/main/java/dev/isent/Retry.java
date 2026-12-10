package dev.isent;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.function.DoubleSupplier;

/** When to retry: full-jitter backoff and {@code retry-after}. */
final class Retry {
  /** Backoff: full jitter over 0.5 s, 1 s, 2 s ... capped at 8 s. */
  static final long BACKOFF_BASE_MS = 500;

  static final long BACKOFF_CAP_MS = 8_000;

  /** A {@code retry-after} longer than this is not waited for: the error is returned. */
  static final long MAX_RETRY_AFTER_MS = 60_000;

  private Retry() {}

  /** Whether a status is worth retrying: 429 and 5xx except 501. */
  static boolean transientStatus(int status) {
    return status == 429 || (status >= 500 && status != 501);
  }

  static long backoffMillis(int attempt, DoubleSupplier random) {
    long ceiling = Math.min(BACKOFF_CAP_MS, BACKOFF_BASE_MS << Math.min(attempt, 20));
    return (long) Math.floor(random.getAsDouble() * ceiling);
  }

  /** RFC 9110's obsolete asctime form, {@code Sun Nov 6 08:49:37 1994}: GMT, without a zone. */
  private static final DateTimeFormatter ASCTIME =
      new DateTimeFormatterBuilder()
          .parseCaseInsensitive()
          .appendPattern("EEE MMM ppd HH:mm:ss uuuu")
          .toFormatter(Locale.US);

  /**
   * {@code retry-after} in milliseconds, from seconds or an HTTP date in any of RFC 9110's three
   * forms. A date is always GMT, whatever the default time zone.
   */
  static OptionalLong parseRetryAfter(String value, Clock clock) {
    if (value == null || value.trim().isEmpty()) {
      return OptionalLong.empty();
    }
    String text = value.trim();
    try {
      double seconds = Double.parseDouble(text);
      if (Double.isNaN(seconds) || Double.isInfinite(seconds)) {
        return OptionalLong.empty();
      }
      return OptionalLong.of(Math.max(0L, (long) Math.ceil(seconds * 1000)));
    } catch (NumberFormatException notSeconds) {
      Instant at = httpDate(text, clock);
      return at == null
          ? OptionalLong.empty()
          : OptionalLong.of(Math.max(0L, at.toEpochMilli() - clock.millis()));
    }
  }

  /**
   * An HTTP date: IMF-fixdate ({@code Sun, 06 Nov 1994 08:49:37 GMT}), RFC 850 ({@code Sunday,
   * 06-Nov-94 08:49:37 GMT}, its two-digit year read as at most 50 years ahead) or asctime ({@code
   * Sun Nov 6 08:49:37 1994}); null for anything else.
   */
  static Instant httpDate(String text, Clock clock) {
    try {
      return ZonedDateTime.parse(text, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
    } catch (DateTimeParseException notImfFixdate) {
      // Try the obsolete forms.
    }
    int thisYear = LocalDate.now(clock.withZone(ZoneOffset.UTC)).getYear();
    DateTimeFormatter rfc850 =
        new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("EEEE, dd-MMM-")
            .appendValueReduced(ChronoField.YEAR, 2, 2, thisYear - 49)
            .appendPattern(" HH:mm:ss 'GMT'")
            .toFormatter(Locale.US);
    for (DateTimeFormatter form : new DateTimeFormatter[] {rfc850, ASCTIME}) {
      try {
        return LocalDateTime.parse(text, form).toInstant(ZoneOffset.UTC);
      } catch (DateTimeParseException notThisForm) {
        // Next form.
      }
    }
    return null;
  }
}
