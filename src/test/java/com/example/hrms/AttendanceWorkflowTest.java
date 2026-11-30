package com.example.hrms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.example.hrms.model.Attendance;

class AttendanceWorkflowTest {

	@Test
	void testCompletedShiftDuration() {
		Attendance att = new Attendance();
		att.setCheckInTime("09:00:00");
		att.setCheckOutTime("17:30:00");

		assertEquals("8h 30m", att.getDuration());
	}

	@Test
	void testExactHourDuration() {
		Attendance att = new Attendance();
		att.setCheckInTime("09:00:00");
		att.setCheckOutTime("18:00:00");

		assertEquals("9h 0m", att.getDuration());
	}

	@Test
	void testActiveShiftDuration() {
		Attendance att = new Attendance();
		att.setCheckInTime("09:00:00");
		att.setCheckOutTime(null);

		String duration = att.getDuration();
		assertNotNull(duration);
		assertTrue(duration.contains("(Active)"));
	}

	@Test
	void testNullTimestampDuration() {
		Attendance att = new Attendance();
		att.setCheckInTime(null);
		assertEquals("—", att.getDuration());
	}
}
