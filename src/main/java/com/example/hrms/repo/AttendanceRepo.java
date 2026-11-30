package com.example.hrms.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import com.example.hrms.model.Attendance;

public interface AttendanceRepo extends JpaRepository<Attendance, Integer> {
	List<Attendance> findByUserIdOrderByDateDesc(int userId);
	Optional<Attendance> findByUserIdAndDate(int userId, String date);
	List<Attendance> findByDateOrderByCheckInTimeAsc(String date);
	List<Attendance> findAllByOrderByDateDesc();
	long countByDateAndStatus(String date, String status);
	long countByDate(String date);

	@Transactional
	@Modifying
	void deleteByUserId(int userId);
}

