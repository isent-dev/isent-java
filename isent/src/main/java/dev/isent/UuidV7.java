package dev.isent;

import java.security.SecureRandom;

/** UUID v7 (RFC 9562): 48-bit Unix milliseconds, then random bits. The default Idempotency-Key. */
final class UuidV7 {
  private static final SecureRandom RANDOM = new SecureRandom();
  private static final char[] HEX = "0123456789abcdef".toCharArray();

  private UuidV7() {}

  static String generate() {
    return generate(System.currentTimeMillis());
  }

  static String generate(long millis) {
    byte[] bytes = new byte[16];
    RANDOM.nextBytes(bytes);
    long ms = millis;
    for (int i = 5; i >= 0; i--) {
      bytes[i] = (byte) (ms & 0xff);
      ms >>>= 8;
    }
    bytes[6] = (byte) (0x70 | (bytes[6] & 0x0f));
    bytes[8] = (byte) (0x80 | (bytes[8] & 0x3f));
    StringBuilder out = new StringBuilder(36);
    for (int i = 0; i < 16; i++) {
      if (i == 4 || i == 6 || i == 8 || i == 10) {
        out.append('-');
      }
      out.append(HEX[(bytes[i] >> 4) & 0xf]).append(HEX[bytes[i] & 0xf]);
    }
    return out.toString();
  }
}
