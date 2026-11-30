package com.example.hrms.config;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.hrms.model.AdminInfo;
import com.example.hrms.model.AppliedJob;
import com.example.hrms.model.Attendance;
import com.example.hrms.model.CompanyNotice;
import com.example.hrms.model.Enquiry;
import com.example.hrms.model.JobInfo;
import com.example.hrms.model.LeaveRequest;
import com.example.hrms.model.Response;
import com.example.hrms.model.User;
import com.example.hrms.repo.AdminInfoRepo;
import com.example.hrms.repo.AppliedJobRepo;
import com.example.hrms.repo.AttendanceRepo;
import com.example.hrms.repo.CompanyNoticeRepo;
import com.example.hrms.repo.EnquiryRepo;
import com.example.hrms.repo.JobInfoRepo;
import com.example.hrms.repo.LeaveRequestRepo;
import com.example.hrms.repo.ResponseRepo;
import com.example.hrms.repo.UserRepo;
import com.example.hrms.util.SecurityUtil;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private AdminInfoRepo adminRepo;

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private JobInfoRepo jobRepo;

	@Autowired
	private AppliedJobRepo appliedJobRepo;

	@Autowired
	private LeaveRequestRepo leaveRepo;

	@Autowired
	private AttendanceRepo attendanceRepo;

	@Autowired
	private CompanyNoticeRepo noticeRepo;

	@Autowired
	private EnquiryRepo enquiryRepo;

	@Autowired
	private ResponseRepo responseRepo;

	@Override
	public void run(String... args) throws Exception {
		seedAdmin();
		seedEmployees();
		seedJobs();
		seedLeaves();
		seedAttendance();
		seedNotices();
		seedEnquiriesAndFeedback();
	}

	private void seedAdmin() {
		if (adminRepo.count() == 0) {
			AdminInfo admin = new AdminInfo();
			admin.setAdminid("admin");
			admin.setPassword(SecurityUtil.hashPassword("admin123"));
			adminRepo.save(admin);
		}
	}

	private void seedEmployees() {
		// Admin user
		if (!userRepo.existsByEmailaddress("admin@hrsynergy.com")) {
			User adminUser = new User();
			adminUser.setName("System Administrator");
			adminUser.setEmailaddress("admin@hrsynergy.com");
			adminUser.setPassword(SecurityUtil.hashPassword("admin123"));
			adminUser.setContactno("9876543210");
			adminUser.setGender("Male");
			adminUser.setRole("ROLE_ADMIN");
			adminUser.setDepartment("Management");
			adminUser.setDesignation("Chief HR Officer");
			adminUser.setSalary(120000.0);
			adminUser.setEmployeeCode("EMP-ADMIN");
			adminUser.setJoiningDate("2023-01-01");
			adminUser.setStatus("ACTIVE");
			adminUser.setQualification("MBA / M.Tech");
			adminUser.setExperience("10 Years");
			adminUser.setKeyskill("HR Strategy, Leadership, Talent Operations");
			adminUser.setAddress("Corporate Headquarters, Tech Park");
			userRepo.save(adminUser);
		}

		// HR user
		if (!userRepo.existsByEmailaddress("hr@hrsynergy.com")) {
			User hrUser = new User();
			hrUser.setName("Priya Sharma");
			hrUser.setEmailaddress("hr@hrsynergy.com");
			hrUser.setPassword(SecurityUtil.hashPassword("hr123"));
			hrUser.setContactno("9876500001");
			hrUser.setGender("Female");
			hrUser.setRole("ROLE_HR");
			hrUser.setDepartment("Human Resources");
			hrUser.setDesignation("HR Specialist");
			hrUser.setSalary(75000.0);
			hrUser.setEmployeeCode("EMP-100");
			hrUser.setJoiningDate("2023-06-15");
			hrUser.setStatus("ACTIVE");
			hrUser.setQualification("MBA - HR");
			hrUser.setExperience("5 Years");
			hrUser.setKeyskill("Recruitment, Employee Relations, Payroll");
			hrUser.setAddress("Sector 62, Noida");
			userRepo.save(hrUser);
		}

		// Employee 1
		if (!userRepo.existsByEmailaddress("john.doe@hrsynergy.com")) {
			User emp1 = new User();
			emp1.setName("John Doe");
			emp1.setEmailaddress("john.doe@hrsynergy.com");
			emp1.setPassword(SecurityUtil.hashPassword("emp123"));
			emp1.setContactno("9123456780");
			emp1.setGender("Male");
			emp1.setRole("ROLE_EMPLOYEE");
			emp1.setDepartment("Engineering");
			emp1.setDesignation("Senior Java Developer");
			emp1.setSalary(85000.0);
			emp1.setEmployeeCode("EMP-101");
			emp1.setJoiningDate("2023-09-01");
			emp1.setStatus("ACTIVE");
			emp1.setQualification("B.Tech (CSE)");
			emp1.setExperience("4 Years");
			emp1.setKeyskill("Java, Spring Boot, MySQL, REST APIs");
			emp1.setAddress("Cyber City, Gurugram");
			userRepo.save(emp1);
		}

		// Employee 2
		if (!userRepo.existsByEmailaddress("sarah.connor@hrsynergy.com")) {
			User emp2 = new User();
			emp2.setName("Sarah Connor");
			emp2.setEmailaddress("sarah.connor@hrsynergy.com");
			emp2.setPassword(SecurityUtil.hashPassword("emp123"));
			emp2.setContactno("9123456781");
			emp2.setGender("Female");
			emp2.setRole("ROLE_EMPLOYEE");
			emp2.setDepartment("Design");
			emp2.setDesignation("UI/UX Designer");
			emp2.setSalary(70000.0);
			emp2.setEmployeeCode("EMP-102");
			emp2.setJoiningDate("2024-01-10");
			emp2.setStatus("ACTIVE");
			emp2.setQualification("B.Des");
			emp2.setExperience("3 Years");
			emp2.setKeyskill("Figma, CSS, Bootstrap, Prototyping");
			emp2.setAddress("Indiranagar, Bangalore");
			userRepo.save(emp2);
		}

		// Employee 3
		if (!userRepo.existsByEmailaddress("rahul.verma@hrsynergy.com")) {
			User emp3 = new User();
			emp3.setName("Rahul Verma");
			emp3.setEmailaddress("rahul.verma@hrsynergy.com");
			emp3.setPassword(SecurityUtil.hashPassword("emp123"));
			emp3.setContactno("9123456782");
			emp3.setGender("Male");
			emp3.setRole("ROLE_EMPLOYEE");
			emp3.setDepartment("Quality Assurance");
			emp3.setDesignation("QA Automation Engineer");
			emp3.setSalary(65000.0);
			emp3.setEmployeeCode("EMP-103");
			emp3.setJoiningDate("2024-03-01");
			emp3.setStatus("ACTIVE");
			emp3.setQualification("MCA");
			emp3.setExperience("2.5 Years");
			emp3.setKeyskill("Selenium, JUnit, Postman, CI/CD");
			emp3.setAddress("Salt Lake, Kolkata");
			userRepo.save(emp3);
		}
	}

	private void seedJobs() {
		if (jobRepo.count() == 0) {
			JobInfo job1 = new JobInfo();
			job1.setTitle("Full Stack Java Engineer");
			job1.setDescription("Looking for experienced Java developer with Spring Boot & Frontend fundamentals.");
			job1.setLocation("Bangalore (Hybrid)");
			job1.setSalary(900000);
			job1.setJobtype("Full Time");
			job1.setPostdate(LocalDate.now().minusDays(5).toString());
			job1.setLastdate(LocalDate.now().plusDays(25).toString());
			jobRepo.save(job1);

			JobInfo job2 = new JobInfo();
			job2.setTitle("HR Operations Associate");
			job2.setDescription("Manage employee onboarding, attendance tracking, and internal campus drives.");
			job2.setLocation("Noida / Delhi NCR");
			job2.setSalary(600000);
			job2.setJobtype("Full Time");
			job2.setPostdate(LocalDate.now().minusDays(3).toString());
			job2.setLastdate(LocalDate.now().plusDays(20).toString());
			jobRepo.save(job2);

			JobInfo job3 = new JobInfo();
			job3.setTitle("DevOps & Cloud Specialist");
			job3.setDescription("Responsible for automated deployments, Docker containers and Linux cloud servers.");
			job3.setLocation("Remote");
			job3.setSalary(1200000);
			job3.setJobtype("Full Time");
			job3.setPostdate(LocalDate.now().minusDays(1).toString());
			job3.setLastdate(LocalDate.now().plusDays(30).toString());
			jobRepo.save(job3);

			// Add sample applications
			if (appliedJobRepo.count() == 0) {
				AppliedJob app1 = new AppliedJob();
				app1.setJobid(job1.getId());
				app1.setTitle(job1.getTitle());
				app1.setName("Amit Kumar");
				app1.setEmailaddress("amit.kumar@example.com");
				app1.setContactno("9876541122");
				app1.setQualification("B.Tech CSE");
				app1.setExperience("3 Years");
				app1.setKeyskill("Java, Spring, Hibernate, SQL");
				app1.setApplieddate(LocalDate.now().minusDays(2).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				app1.setStatus("SHORTLISTED");
				app1.setDescription(job1.getDescription());
				appliedJobRepo.save(app1);

				AppliedJob app2 = new AppliedJob();
				app2.setJobid(job2.getId());
				app2.setTitle(job2.getTitle());
				app2.setName("Neha Gupta");
				app2.setEmailaddress("neha.gupta@example.com");
				app2.setContactno("9876543344");
				app2.setQualification("MBA HR");
				app2.setExperience("2 Years");
				app2.setKeyskill("HRMS, Payroll, Onboarding");
				app2.setApplieddate(LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				app2.setStatus("APPLIED");
				app2.setDescription(job2.getDescription());
				appliedJobRepo.save(app2);
			}
		}
	}

	private void seedLeaves() {
		if (leaveRepo.count() == 0) {
			Optional<User> empOpt = userRepo.findByEmailaddress("john.doe@hrsynergy.com");
			if (empOpt.isPresent()) {
				User emp = empOpt.get();

				LeaveRequest req1 = new LeaveRequest();
				req1.setUserId(emp.getUserid());
				req1.setEmployeeName(emp.getName());
				req1.setEmployeeEmail(emp.getEmailaddress());
				req1.setDepartment(emp.getDepartment());
				req1.setLeaveType("Casual Leave");
				req1.setStartDate(LocalDate.now().plusDays(2).toString());
				req1.setEndDate(LocalDate.now().plusDays(4).toString());
				req1.setTotalDays(3);
				req1.setReason("Attending family wedding ceremony");
				req1.setAppliedDate(LocalDate.now().minusDays(1).toString());
				req1.setStatus("PENDING");
				leaveRepo.save(req1);

				LeaveRequest req2 = new LeaveRequest();
				req2.setUserId(emp.getUserid());
				req2.setEmployeeName(emp.getName());
				req2.setEmployeeEmail(emp.getEmailaddress());
				req2.setDepartment(emp.getDepartment());
				req2.setLeaveType("Sick Leave");
				req2.setStartDate(LocalDate.now().minusDays(10).toString());
				req2.setEndDate(LocalDate.now().minusDays(9).toString());
				req2.setTotalDays(2);
				req2.setReason("Viral fever recovery");
				req2.setAppliedDate(LocalDate.now().minusDays(11).toString());
				req2.setStatus("APPROVED");
				req2.setAdminRemarks("Approved. Take care.");
				leaveRepo.save(req2);
			}

			Optional<User> emp2Opt = userRepo.findByEmailaddress("sarah.connor@hrsynergy.com");
			if (emp2Opt.isPresent()) {
				User emp2 = emp2Opt.get();
				LeaveRequest req3 = new LeaveRequest();
				req3.setUserId(emp2.getUserid());
				req3.setEmployeeName(emp2.getName());
				req3.setEmployeeEmail(emp2.getEmailaddress());
				req3.setDepartment(emp2.getDepartment());
				req3.setLeaveType("Paid Leave");
				req3.setStartDate(LocalDate.now().plusDays(5).toString());
				req3.setEndDate(LocalDate.now().plusDays(6).toString());
				req3.setTotalDays(2);
				req3.setReason("Personal emergency");
				req3.setAppliedDate(LocalDate.now().toString());
				req3.setStatus("PENDING");
				leaveRepo.save(req3);
			}
		}
	}

	private void seedAttendance() {
		String today = LocalDate.now().toString();
		if (attendanceRepo.countByDate(today) == 0) {
			userRepo.findAll().forEach(u -> {
				if ("ROLE_EMPLOYEE".equals(u.getRole())) {
					Attendance att = new Attendance();
					att.setUserId(u.getUserid());
					att.setEmployeeName(u.getName());
					att.setEmployeeEmail(u.getEmailaddress());
					att.setDepartment(u.getDepartment());
					att.setDate(today);
					att.setCheckInTime("09:15:00");
					att.setCheckOutTime("18:05:00");
					att.setStatus("PRESENT");
					att.setRemarks("On-time check-in");
					attendanceRepo.save(att);
				}
			});
		}
	}

	private void seedNotices() {
		if (noticeRepo.count() == 0) {
			CompanyNotice n1 = new CompanyNotice();
			n1.setTitle("Annual HR Synergy Tech Summit 2026");
			n1.setContent("All engineering and HR team members are invited to participate in the keynote presentations and innovation challenges.");
			n1.setCategory("EVENT");
			n1.setEventDate(LocalDate.now().plusDays(14).toString());
			n1.setPostedDate(LocalDate.now().minusDays(2).toString());
			n1.setPostedBy("HR Management");
			noticeRepo.save(n1);

			CompanyNotice n2 = new CompanyNotice();
			n2.setTitle("Updated Leave & Remote Work Policy");
			n2.setContent("Please review the updated HR policy regarding hybrid work attendance and holiday allowances effective from this month.");
			n2.setCategory("ANNOUNCEMENT");
			n2.setEventDate(LocalDate.now().plusDays(7).toString());
			n2.setPostedDate(LocalDate.now().minusDays(1).toString());
			n2.setPostedBy("Operations Team");
			noticeRepo.save(n2);
		}
	}

	private void seedEnquiriesAndFeedback() {
		if (enquiryRepo.count() == 0) {
			Enquiry enq = new Enquiry();
			enq.setName("Vikram Malhotra");
			enq.setEmailaddress("vikram.m@domain.com");
			enq.setContactno("9811223344");
			enq.setAddress("Mumbai");
			enq.setEnquirytext("Interested in HR Synergy enterprise licensing and custom modules.");
			enquiryRepo.save(enq);
		}

		if (responseRepo.count() == 0) {
			Response res = new Response();
			res.setResponsetype("feedback");
			res.setSubject("Dashboard Usability");
			res.setResponsetext("The new employee dashboard is very intuitive and responsive.");
			res.setName("Sarah Connor");
			res.setContactno("9123456781");
			res.setPostdate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
			responseRepo.save(res);
		}
	}
}
