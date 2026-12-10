package dataAccess;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Pasahitzak ez dira inoiz testu laposan gordetzen: PBKDF2 + gatza (salt).
 * Datu-basean "gatza:hash" formatuan gordetzen da (Base64).
 */
public final class PasswordUtil {
	private static final int ITERATIONS = 120_000;
	private static final int KEY_BITS = 256;
	private static final int SALT_BYTES = 16;

	private PasswordUtil() {
	}

	public static String hash(String password) {
		byte[] salt = new byte[SALT_BYTES];
		new SecureRandom().nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt) + ":"
				+ Base64.getEncoder().encodeToString(pbkdf2(password, salt));
	}

	public static boolean matches(String password, String stored) {
		if (password == null || stored == null)
			return false;
		String[] parts = stored.split(":");
		if (parts.length != 2)
			return false;
		byte[] salt = Base64.getDecoder().decode(parts[0]);
		byte[] expected = Base64.getDecoder().decode(parts[1]);
		return MessageDigest.isEqual(expected, pbkdf2(password, salt));
	}

	private static byte[] pbkdf2(String password, byte[] salt) {
		try {
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException(e);
		}
	}
}