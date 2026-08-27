package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de senha com PBKDF2-HMAC-SHA256, que já vem na JVM — não precisa de
 * dependência externa como o BCrypt precisaria.
 *
 * O formato armazenado é auto-descritivo, no estilo do Django:
 *
 *   pbkdf2_sha256$&lt;iterações&gt;$&lt;salt base64&gt;$&lt;hash base64&gt;
 *
 * Guardar o número de iterações junto permite aumentá-lo no futuro sem
 * invalidar as senhas já gravadas.
 */
public final class PasswordHasher {
  private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
  private static final String PREFIX = "pbkdf2_sha256";
  private static final int ITERATIONS = 120_000;
  private static final int KEY_LENGTH = 256;
  private static final int SALT_BYTES = 16;
  private static final SecureRandom RANDOM = new SecureRandom();

  private PasswordHasher() {
  }

  public static String hash(String rawPassword) {
    byte[] salt = new byte[SALT_BYTES];
    RANDOM.nextBytes(salt);

    byte[] key = derive(rawPassword, salt, ITERATIONS);

    return PREFIX + "$" + ITERATIONS
      + "$" + Base64.getEncoder().encodeToString(salt)
      + "$" + Base64.getEncoder().encodeToString(key);
  }

  public static boolean matches(String rawPassword, String storedHash) {
    if (rawPassword == null || storedHash == null) {
      return false;
    }

    String[] parts = storedHash.split("\\$");
    if (parts.length != 4 || !PREFIX.equals(parts[0])) {
      return false;
    }

    int iterations;
    try {
      iterations = Integer.parseInt(parts[1]);
    } catch (NumberFormatException e) {
      return false;
    }

    byte[] salt = Base64.getDecoder().decode(parts[2]);
    byte[] expected = Base64.getDecoder().decode(parts[3]);

    // MessageDigest.isEqual compara em tempo constante.
    return MessageDigest.isEqual(expected, derive(rawPassword, salt, iterations));
  }

  public static boolean isHashed(String value) {
    return value != null && value.startsWith(PREFIX + "$");
  }

  private static byte[] derive(String rawPassword, byte[] salt, int iterations) {
    try {
      PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, iterations, KEY_LENGTH);
      return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
    } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
      throw new IllegalStateException("PBKDF2 indisponível nesta JVM", e);
    }
  }
}
