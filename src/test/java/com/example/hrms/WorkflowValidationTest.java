package com.example.hrms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;

class WorkflowValidationTest {

	@Test
	void testLeaveDateRangeCalculation() {
		LocalDate start = LocalDate.of(2026, 11, 1);
		LocalDate end = LocalDate.of(2026, 11, 5);

		long days = ChronoUnit.DAYS.between(start, end) + 1;
		assertEquals(5, days);
		assertFalse(end.isBefore(start));
	}

	@Test
	void testLeaveDateRangeInvalid() {
		LocalDate start = LocalDate.of(2026, 11, 10);
		LocalDate end = LocalDate.of(2026, 11, 5);

		assertTrue(end.isBefore(start));
	}

	@Test
	void testJobDeadlineValidation() {
		LocalDate pastDeadline = LocalDate.now().minusDays(1);
		LocalDate futureDeadline = LocalDate.now().plusDays(10);

		assertTrue(pastDeadline.isBefore(LocalDate.now()));
		assertFalse(futureDeadline.isBefore(LocalDate.now()));
	}

	@Test
	void testLeaveBalanceQuotaCalculation() {
		int casualEntitlement = 12;
		int casualUsed = 3;
		int requestedDays = 5;

		int remaining = casualEntitlement - casualUsed;
		assertEquals(9, remaining);
		assertTrue(casualUsed + requestedDays <= casualEntitlement);

		// Exceeds quota test
		int excessiveDays = 10;
		assertTrue(casualUsed + excessiveDays > casualEntitlement);
	}
}
