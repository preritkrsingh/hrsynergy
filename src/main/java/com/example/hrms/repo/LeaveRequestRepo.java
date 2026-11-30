package com.example.hrms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import com.example.hrms.model.LeaveRequest;

public interface LeaveRequestRepo extends JpaRepository<LeaveRequest, Integer> {
	List<LeaveRequest> findByUserIdOrderByAppliedDateDesc(int userId);
	List<LeaveRequest> findByStatus(String status);
	List<LeaveRequest> findAllByOrderByIdDesc();
	long countByStatus(String status);
	long countByUserIdAndStatus(int userId, String status);
	List<LeaveRequest> findByUserIdAndStatus(int userId, String status);

	@Transactional
	@Modifying
	void deleteByUserId(int userId);
}

