package com.example.demo.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Hash {
	private static final int SALT_LENGTH_BYTES = 16;
	private static final int HASH_ITERATIONS = 600_000;
	private static final int HASH_LENGTH_BITS = 256;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private Hash() {
	}

	public static String generateSalt() {
		byte[] salt = new byte[SALT_LENGTH_BYTES];
		SECURE_RANDOM.nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}

	public static String hashPassword(String password, String salt) {
		byte[] saltBytes = Base64.getDecoder().decode(salt);
		if (saltBytes.length != SALT_LENGTH_BYTES) {
			throw new IllegalArgumentException("Invalid password salt length.");
		}

		char[] passwordChars = password.toCharArray();
		PBEKeySpec keySpec = new PBEKeySpec(passwordChars, saltBytes, HASH_ITERATIONS, HASH_LENGTH_BITS);
		try {
			byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
					.generateSecret(keySpec).getEncoded();
			try {
				return HexFormat.of().formatHex(hash);
			} finally {
				Arrays.fill(hash, (byte) 0);
			}
		} catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Password hashing failed.", ex);
		} finally {
			keySpec.clearPassword();
			Arrays.fill(passwordChars, '\0');
			Arrays.fill(saltBytes, (byte) 0);
		}
	}

	public static boolean passwordMatches(String password, String salt, String expectedHash) {
		if (password == null || salt == null || expectedHash == null) {
			return false;
		}

		byte[] actualHash = HexFormat.of().parseHex(hashPassword(password, salt));
		byte[] expectedHashBytes = HexFormat.of().parseHex(expectedHash);
		try {
			return MessageDigest.isEqual(actualHash, expectedHashBytes);
		} finally {
			Arrays.fill(actualHash, (byte) 0);
			Arrays.fill(expectedHashBytes, (byte) 0);
		}
	}

}
