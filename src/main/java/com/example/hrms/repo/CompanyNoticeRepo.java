package com.example.hrms.repo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.hrms.model.CompanyNotice;

public interface CompanyNoticeRepo extends JpaRepository<CompanyNotice, Integer> {
	List<CompanyNotice> findAllByOrderByIdDesc();
	List<CompanyNotice> findTop5ByOrderByIdDesc();
}
