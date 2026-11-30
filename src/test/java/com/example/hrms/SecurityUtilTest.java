package com.example.hrms;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.example.hrms.util.SecurityUtil;

class SecurityUtilTest {

	@Test
	void testPasswordHashing() {
		String raw = "empSecure123";
		String hash = SecurityUtil.hashPassword(raw);

		assertNotEquals(raw, hash);
		assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
		assertTrue(SecurityUtil.checkPassword(raw, hash));
		assertFalse(SecurityUtil.checkPassword("wrongPassword", hash));
	}

	@Test
	void testLegacyPasswordCompatibility() {
		String legacyPlaintext = "admin123";
		assertTrue(SecurityUtil.checkPassword("admin123", legacyPlaintext));
		assertFalse(SecurityUtil.checkPassword("wrong123", legacyPlaintext));
	}

	@Test
	void testNullAndEmptyHandling() {
		assertFalse(SecurityUtil.checkPassword(null, "someHash"));
		assertFalse(SecurityUtil.checkPassword("password", null));
		assertFalse(SecurityUtil.checkPassword(null, null));
	}
}
