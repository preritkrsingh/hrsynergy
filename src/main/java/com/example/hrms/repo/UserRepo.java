package com.example.hrms.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.hrms.model.User;

public interface UserRepo extends JpaRepository<User, Integer> { 
	Optional<User> findByEmailaddress(String emailaddress);
	Optional<User> findByEmailaddressAndPassword(String emailaddress, String password);
	List<User> findByRole(String role);
	List<User> findByNameContainingIgnoreCaseOrEmailaddressContainingIgnoreCaseOrDepartmentContainingIgnoreCase(String name, String email, String department);
	long countByRole(String role);
	boolean existsByEmailaddress(String emailaddress);
	boolean existsByEmployeeCode(String employeeCode);
	Optional<User> findByEmployeeCode(String employeeCode);
	List<User> findByDepartment(String department);

	@Query("SELECT DISTINCT u.department FROM User u WHERE u.department IS NOT NULL AND u.department != ''")
	List<String> findDistinctDepartments();
}

