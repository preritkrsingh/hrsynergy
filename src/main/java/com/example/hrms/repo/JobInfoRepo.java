package com.example.hrms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.hrms.model.JobInfo;

public interface JobInfoRepo extends JpaRepository<JobInfo, Integer> {
	List<JobInfo> findAllByOrderByIdDesc();
}
