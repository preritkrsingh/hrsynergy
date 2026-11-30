package com.example.hrms.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.hrms.dto.JobInfoDto;
import com.example.hrms.dto.UserDto;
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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

	@Autowired
	private UserRepo urepo;

	@Autowired
	private JobInfoRepo jrepo;

	@Autowired
	private EnquiryRepo erepo;

	@Autowired
	private AdminInfoRepo airepo;

	@Autowired
	private ResponseRepo rrepo;

	@Autowired
	private AppliedJobRepo ajrepo;

	@Autowired
	private LeaveRequestRepo leaveRepo;

	@Autowired
	private AttendanceRepo attendanceRepo;

	@Autowired
	private CompanyNoticeRepo noticeRepo;

	private boolean isAuthorized(HttpSession session) {
		return session.getAttribute("admin") != null
				|| "ROLE_ADMIN".equals(session.getAttribute("userRole"))
				|| "ROLE_HR".equals(session.getAttribute("userRole"));
	}

	// ==================== DASHBOARD ====================
	@GetMapping("/admin/admindashboard")
	public String showAdminDashboard(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}

		String today = LocalDate.now().toString();

		model.addAttribute("usercounter", urepo.count());
		model.addAttribute("employeeCount", urepo.countByRole("ROLE_EMPLOYEE"));
		model.addAttribute("pendingLeavesCount", leaveRepo.countByStatus("PENDING"));
		model.addAttribute("todayAttendanceCount", attendanceRepo.countByDateAndStatus(today, "PRESENT"));
		model.addAttribute("openPositionsCount", jrepo.count());
		model.addAttribute("totalApplicationsCount", ajrepo.count());

		// Recent data previews
		List<LeaveRequest> recentLeaves = leaveRepo.findAllByOrderByIdDesc();
		model.addAttribute("recentLeaves", recentLeaves.size() > 5 ? recentLeaves.subList(0, 5) : recentLeaves);

		List<AppliedJob> recentApplications = ajrepo.findAllByOrderByIdDesc();
		model.addAttribute("recentApplications",
				recentApplications.size() > 5 ? recentApplications.subList(0, 5) : recentApplications);

		model.addAttribute("todayAttendance", attendanceRepo.findByDateOrderByCheckInTimeAsc(today));
		model.addAttribute("todayDate", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));
		model.addAttribute("activeTab", "dashboard");

		return "admin/admindashboard";
	}

	// ==================== EMPLOYEE MANAGEMENT ====================
	@GetMapping("/admin/employees")
	public String viewEmployees(@RequestParam(value = "search", required = false) String search,
			@RequestParam(value = "department", required = false) String department,
			HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}

		List<User> employees;
		boolean hasSearch = search != null && !search.trim().isEmpty();
		boolean hasDept = department != null && !department.trim().isEmpty() && !"ALL".equalsIgnoreCase(department.trim());

		if (hasSearch && hasDept) {
			employees = urepo.findByNameContainingIgnoreCaseOrEmailaddressContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
					search.trim(), search.trim(), search.trim()).stream()
					.filter(u -> department.trim().equalsIgnoreCase(u.getDepartment()))
					.toList();
		} else if (hasSearch) {
			employees = urepo.findByNameContainingIgnoreCaseOrEmailaddressContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
					search.trim(), search.trim(), search.trim());
		} else if (hasDept) {
			employees = urepo.findByDepartment(department.trim());
		} else {
			employees = urepo.findAll();
		}

		model.addAttribute("employees", employees);
		model.addAttribute("departments", urepo.findDistinctDepartments());
		model.addAttribute("searchQuery", search);
		model.addAttribute("selectedDepartment", hasDept ? department.trim() : "ALL");
		model.addAttribute("activeTab", "employees");
		return "admin/employees";
	}

	@GetMapping("/admin/employees/add")
	public String showAddEmployeeForm(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		model.addAttribute("userDto", new UserDto());
		model.addAttribute("activeTab", "employees");
		return "admin/addemployee";
	}

	@PostMapping("/admin/employees/add")
	public String saveEmployee(@ModelAttribute UserDto dto, HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}

		if (dto.getEmailaddress() == null || dto.getEmailaddress().trim().isEmpty()) {
			attrib.addFlashAttribute("error", "Email address is required.");
			return "redirect:/admin/employees/add";
		}

		String cleanEmail = dto.getEmailaddress().trim().toLowerCase();
		if (urepo.existsByEmailaddress(cleanEmail)) {
			attrib.addFlashAttribute("error", "Email '" + cleanEmail + "' is already registered to another employee.");
			return "redirect:/admin/employees/add";
		}

		if (dto.getEmployeeCode() != null && !dto.getEmployeeCode().trim().isEmpty()) {
			if (urepo.existsByEmployeeCode(dto.getEmployeeCode().trim())) {
				attrib.addFlashAttribute("error", "Employee Code '" + dto.getEmployeeCode().trim() + "' is already in use.");
				return "redirect:/admin/employees/add";
			}
		}

		if (dto.getSalary() != null && dto.getSalary() < 0) {
			attrib.addFlashAttribute("error", "Monthly salary cannot be negative.");
			return "redirect:/admin/employees/add";
		}

		try {
			User user = new User();
			user.setName(dto.getName());
			user.setEmailaddress(cleanEmail);
			user.setContactno(dto.getContactno());
			user.setGender(dto.getGender());
			user.setDepartment(dto.getDepartment());
			user.setDesignation(dto.getDesignation());
			user.setSalary(dto.getSalary() != null ? dto.getSalary() : 0.0);
			user.setRole(dto.getRole() != null && !dto.getRole().trim().isEmpty() ? dto.getRole() : "ROLE_EMPLOYEE");
			user.setStatus(dto.getStatus() != null && !dto.getStatus().trim().isEmpty() ? dto.getStatus() : "ACTIVE");
			user.setEmployeeCode(dto.getEmployeeCode() != null && !dto.getEmployeeCode().trim().isEmpty()
					? dto.getEmployeeCode().trim()
					: "EMP-" + (100 + urepo.count() + 1));
			user.setJoiningDate(dto.getJoiningDate() != null && !dto.getJoiningDate().isEmpty() ? dto.getJoiningDate()
					: LocalDate.now().toString());
			user.setPassword(SecurityUtil.hashPassword(
					dto.getPassword() != null && !dto.getPassword().isEmpty() ? dto.getPassword() : "emp123"));
			user.setQualification(dto.getQualification());
			user.setExperience(dto.getExperience());
			user.setKeyskill(dto.getKeyskill());
			user.setAddress(dto.getAddress());

			urepo.save(user);
			attrib.addFlashAttribute("msg", "Employee '" + user.getName() + "' onboarded successfully!");
			return "redirect:/admin/employees";
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to add employee: " + e.getMessage());
			return "redirect:/admin/employees/add";
		}
	}

	@GetMapping("/admin/employees/edit/{id}")
	public String showEditEmployeeForm(@PathVariable("id") int id, HttpSession session, Model model,
			RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<User> empOpt = urepo.findById(id);
		if (empOpt.isEmpty()) {
			attrib.addFlashAttribute("error", "Employee not found");
			return "redirect:/admin/employees";
		}
		model.addAttribute("employee", empOpt.get());
		model.addAttribute("activeTab", "employees");
		return "admin/editemployee";
	}

	@PostMapping("/admin/employees/edit/{id}")
	public String updateEmployee(@PathVariable("id") int id, @ModelAttribute UserDto dto, HttpSession session,
			RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<User> empOpt = urepo.findById(id);
		if (empOpt.isEmpty()) {
			attrib.addFlashAttribute("error", "Employee not found");
			return "redirect:/admin/employees";
		}

		if (dto.getEmployeeCode() != null && !dto.getEmployeeCode().trim().isEmpty()) {
			Optional<User> codeOwner = urepo.findByEmployeeCode(dto.getEmployeeCode().trim());
			if (codeOwner.isPresent() && codeOwner.get().getUserid() != id) {
				attrib.addFlashAttribute("error", "Employee Code '" + dto.getEmployeeCode().trim() + "' is already assigned to another staff member.");
				return "redirect:/admin/employees/edit/" + id;
			}
		}

		if (dto.getSalary() != null && dto.getSalary() < 0) {
			attrib.addFlashAttribute("error", "Monthly salary cannot be negative.");
			return "redirect:/admin/employees/edit/" + id;
		}

		try {
			User user = empOpt.get();
			user.setName(dto.getName());
			user.setContactno(dto.getContactno());
			user.setGender(dto.getGender());
			user.setDepartment(dto.getDepartment());
			user.setDesignation(dto.getDesignation());
			user.setSalary(dto.getSalary());
			user.setRole(dto.getRole());
			user.setStatus(dto.getStatus());
			if (dto.getEmployeeCode() != null && !dto.getEmployeeCode().trim().isEmpty()) {
				user.setEmployeeCode(dto.getEmployeeCode().trim());
			}
			user.setJoiningDate(dto.getJoiningDate());
			user.setQualification(dto.getQualification());
			user.setExperience(dto.getExperience());
			user.setKeyskill(dto.getKeyskill());
			user.setAddress(dto.getAddress());

			if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
				user.setPassword(SecurityUtil.hashPassword(dto.getPassword().trim()));
			}

			urepo.save(user);
			attrib.addFlashAttribute("msg", "Employee details updated successfully!");
			return "redirect:/admin/employees";
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Update failed: " + e.getMessage());
			return "redirect:/admin/employees";
		}
	}

	@GetMapping("/admin/employees/delete/{id}")
	public String deleteEmployee(@PathVariable("id") int id, HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<User> empOpt = urepo.findById(id);
		if (empOpt.isPresent()) {
			User emp = empOpt.get();
			// Prevent deleting system admin
			if ("ROLE_ADMIN".equals(emp.getRole()) && emp.getEmailaddress() != null && emp.getEmailaddress().contains("admin")) {
				attrib.addFlashAttribute("error", "Cannot delete default system administrator account.");
			} else {
				// Cascading cleanup of dependent records to avoid database FK violations
				attendanceRepo.deleteByUserId(emp.getUserid());
				leaveRepo.deleteByUserId(emp.getUserid());
				List<AppliedJob> apps = ajrepo.findByEmailaddressOrderByIdDesc(emp.getEmailaddress());
				if (!apps.isEmpty()) {
					ajrepo.deleteAll(apps);
				}
				urepo.delete(emp);
				attrib.addFlashAttribute("msg", "Employee record and all associated records safely removed.");
			}
		} else {
			attrib.addFlashAttribute("error", "Employee not found.");
		}
		return "redirect:/admin/employees";
	}


	// Legacy view for job seekers compatibility
	@GetMapping("/admin/jobseeker")
	public String viewUsers(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		List<User> users = urepo.findAll();
		model.addAttribute("users", users);
		model.addAttribute("activeTab", "jobseekers");
		return "admin/jobseeker";
	}

	// ==================== LEAVE MANAGEMENT ====================
	@GetMapping("/admin/leaves")
	public String viewLeaves(@RequestParam(value = "status", required = false) String status, HttpSession session,
			Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}

		List<LeaveRequest> leaves;
		if (status != null && !status.isEmpty() && !"ALL".equalsIgnoreCase(status)) {
			leaves = leaveRepo.findByStatus(status.toUpperCase());
			model.addAttribute("selectedStatus", status.toUpperCase());
		} else {
			leaves = leaveRepo.findAllByOrderByIdDesc();
			model.addAttribute("selectedStatus", "ALL");
		}

		model.addAttribute("leaves", leaves);
		model.addAttribute("pendingCount", leaveRepo.countByStatus("PENDING"));
		model.addAttribute("approvedCount", leaveRepo.countByStatus("APPROVED"));
		model.addAttribute("rejectedCount", leaveRepo.countByStatus("REJECTED"));
		model.addAttribute("activeTab", "leaves");

		return "admin/leaves";
	}

	@PostMapping("/admin/leaves/action")
	public String takeLeaveAction(@RequestParam("id") int id, @RequestParam("action") String action,
			@RequestParam(value = "remarks", required = false) String remarks, HttpSession session,
			RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<LeaveRequest> leaveOpt = leaveRepo.findById(id);
		if (leaveOpt.isPresent()) {
			LeaveRequest leave = leaveOpt.get();

			// Security Rule: Prevent self-approval of leaves
			AdminInfo currentAdmin = (AdminInfo) session.getAttribute("admin");
			User currentUser = (User) session.getAttribute("user");
			String adminId = currentAdmin != null ? currentAdmin.getAdminid() : "";
			int currentUserId = currentUser != null ? currentUser.getUserid() : -1;
			String currentUserEmail = currentUser != null ? currentUser.getEmailaddress() : "";

			if ((currentUserId > 0 && leave.getUserId() == currentUserId) ||
				(currentUserEmail != null && !currentUserEmail.isEmpty() && currentUserEmail.equalsIgnoreCase(leave.getEmployeeEmail())) ||
				(adminId != null && !adminId.isEmpty() && adminId.equalsIgnoreCase(leave.getEmployeeEmail()))) {
				attrib.addFlashAttribute("error", "Self-Approval Violation: You cannot approve or reject your own leave request. Another administrator must review it.");
				return "redirect:/admin/leaves";
			}

			if ("APPROVE".equalsIgnoreCase(action)) {
				leave.setStatus("APPROVED");
				leave.setAdminRemarks(remarks != null && !remarks.isEmpty() ? remarks : "Approved by HR");
				attrib.addFlashAttribute("msg", "Leave request has been approved.");
			} else if ("REJECT".equalsIgnoreCase(action)) {
				leave.setStatus("REJECTED");
				leave.setAdminRemarks(remarks != null && !remarks.isEmpty() ? remarks : "Rejected by HR");
				attrib.addFlashAttribute("msg", "Leave request has been rejected.");
			} else {
				attrib.addFlashAttribute("error", "Invalid leave action specified.");
				return "redirect:/admin/leaves";
			}
			leaveRepo.save(leave);
		} else {
			attrib.addFlashAttribute("error", "Leave request not found.");
		}
		return "redirect:/admin/leaves";
	}

	// ==================== ATTENDANCE MANAGEMENT ====================
	@GetMapping("/admin/attendance")
	public String viewAttendance(@RequestParam(value = "date", required = false) String date, HttpSession session,
			Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}

		String targetDate = (date != null && !date.trim().isEmpty()) ? date.trim() : LocalDate.now().toString();

		List<Attendance> attendanceList = attendanceRepo.findByDateOrderByCheckInTimeAsc(targetDate);
		model.addAttribute("attendanceList", attendanceList);
		model.addAttribute("selectedDate", targetDate);
		model.addAttribute("presentCount", attendanceRepo.countByDateAndStatus(targetDate, "PRESENT"));
		model.addAttribute("totalEmployees", urepo.countByRole("ROLE_EMPLOYEE"));
		model.addAttribute("activeTab", "attendance");

		return "admin/attendance";
	}

	// ==================== RECRUITMENT MODULE ====================
	@GetMapping("/admin/postjob")
	public String showPostJob(Model model, HttpSession session) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		JobInfoDto jdto = new JobInfoDto();
		model.addAttribute("jdto", jdto);
		model.addAttribute("activeTab", "jobs");
		return "admin/postjob";
	}

	@PostMapping("/admin/postjob")
	public String saveJob(@ModelAttribute JobInfoDto jdto, HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		if (jdto.getTitle() == null || jdto.getTitle().trim().isEmpty()) {
			attrib.addFlashAttribute("error", "Job title is required.");
			return "redirect:/admin/postjob";
		}
		try {
			JobInfo ji = new JobInfo();
			ji.setTitle(jdto.getTitle().trim());
			ji.setDescription(jdto.getDescription());
			ji.setLocation(jdto.getLocation());
			ji.setSalary(jdto.getSalary());
			ji.setJobtype(jdto.getJobtype());
			ji.setLastdate(jdto.getLastdate());
			ji.setPostdate(LocalDate.now().toString());
			jrepo.save(ji);
			attrib.addFlashAttribute("msg", "Job position posted successfully!");
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to post job: " + e.getMessage());
		}
		return "redirect:/admin/viewjob";
	}

	@GetMapping("/admin/editjob/{id}")
	public String showEditJob(@PathVariable("id") int id, HttpSession session, Model model, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<JobInfo> jiOpt = jrepo.findById(id);
		if (jiOpt.isEmpty()) {
			attrib.addFlashAttribute("error", "Job posting not found.");
			return "redirect:/admin/viewjob";
		}
		JobInfo job = jiOpt.get();
		JobInfoDto jdto = new JobInfoDto();
		jdto.setTitle(job.getTitle());
		jdto.setDescription(job.getDescription());
		jdto.setLocation(job.getLocation());
		jdto.setSalary(job.getSalary());
		jdto.setJobtype(job.getJobtype());
		jdto.setLastdate(job.getLastdate());
		model.addAttribute("jdto", jdto);
		model.addAttribute("jobId", job.getId());
		model.addAttribute("activeTab", "jobs");
		return "admin/editjob";
	}

	@PostMapping("/admin/editjob/{id}")
	public String updateJob(@PathVariable("id") int id, @ModelAttribute JobInfoDto jdto, HttpSession session,
			RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<JobInfo> jiOpt = jrepo.findById(id);
		if (jiOpt.isEmpty()) {
			attrib.addFlashAttribute("error", "Job posting not found.");
			return "redirect:/admin/viewjob";
		}
		try {
			JobInfo job = jiOpt.get();
			job.setTitle(jdto.getTitle());
			job.setDescription(jdto.getDescription());
			job.setLocation(jdto.getLocation());
			job.setSalary(jdto.getSalary());
			job.setJobtype(jdto.getJobtype());
			job.setLastdate(jdto.getLastdate());
			jrepo.save(job);
			attrib.addFlashAttribute("msg", "Job vacancy updated successfully!");
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to update job: " + e.getMessage());
		}
		return "redirect:/admin/viewjob";
	}

	@GetMapping("/admin/viewjob")
	public String showPostedJobs(Model model, HttpSession session) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		List<JobInfo> postedJobsList = jrepo.findAllByOrderByIdDesc();
		model.addAttribute("postedJobs", postedJobsList);
		model.addAttribute("activeTab", "jobs");
		return "admin/postedJobs";
	}

	// Fix for the delete jobs bug!
	@GetMapping("/admin/deleteJobs")
	public String deleteJobs(@RequestParam("id") int id, HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<JobInfo> jiOpt = jrepo.findById(id);
		if (jiOpt.isPresent()) {
			jrepo.delete(jiOpt.get());
			attrib.addFlashAttribute("msg", "Job posting removed successfully.");
		} else {
			attrib.addFlashAttribute("error", "Job posting not found.");
		}
		return "redirect:/admin/viewjob";
	}


	@GetMapping("/admin/appliedjobs")
	public String viewAppliedJobs(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		List<AppliedJob> aj = ajrepo.findAllByOrderByIdDesc();
		model.addAttribute("aj", aj);
		model.addAttribute("activeTab", "applications");
		return "admin/appliedjobs";
	}

	@PostMapping("/admin/appliedjob/status")
	public String updateApplicationStatus(@RequestParam("id") int id, @RequestParam("status") String status,
			HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<AppliedJob> ajOpt = ajrepo.findById(id);
		if (ajOpt.isPresent()) {
			AppliedJob app = ajOpt.get();
			app.setStatus(status);
			ajrepo.save(app);
			attrib.addFlashAttribute("msg", "Applicant status updated to " + status);
		} else {
			attrib.addFlashAttribute("error", "Application not found.");
		}
		return "redirect:/admin/appliedjobs";
	}

	// ==================== COMPANY NOTICES / EVENTS ====================
	@GetMapping("/admin/notices")
	public String viewNotices(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		model.addAttribute("notices", noticeRepo.findAllByOrderByIdDesc());
		model.addAttribute("noticeDto", new CompanyNotice());
		model.addAttribute("activeTab", "notices");
		return "admin/notices";
	}

	@PostMapping("/admin/notices/add")
	public String saveNotice(@ModelAttribute CompanyNotice notice, HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		try {
			notice.setPostedDate(LocalDate.now().toString());
			notice.setPostedBy("HR Administration");
			noticeRepo.save(notice);
			attrib.addFlashAttribute("msg", "Company announcement published successfully!");
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to publish notice: " + e.getMessage());
		}
		return "redirect:/admin/notices";
	}

	@GetMapping("/admin/notices/delete/{id}")
	public String deleteNotice(@PathVariable("id") int id, HttpSession session, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<CompanyNotice> nOpt = noticeRepo.findById(id);
		if (nOpt.isPresent()) {
			noticeRepo.delete(nOpt.get());
			attrib.addFlashAttribute("msg", "Notice deleted successfully.");
		}
		return "redirect:/admin/notices";
	}

	// ==================== ENQUIRIES & FEEDBACK ====================
	@GetMapping("/admin/enquiries")
	public String viewEnquiries(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		List<Enquiry> enq = erepo.findAll();
		model.addAttribute("enq", enq);
		model.addAttribute("activeTab", "enquiries");
		return "admin/enquiries";
	}

	@GetMapping("/admin/deleteenq")
	public String deleteEnquiry(HttpSession session, @RequestParam("id") int id, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<Enquiry> eOpt = erepo.findById(id);
		if (eOpt.isPresent()) {
			erepo.delete(eOpt.get());
			attrib.addFlashAttribute("msg", "Enquiry deleted successfully.");
		}
		return "redirect:/admin/enquiries";
	}

	@GetMapping("/admin/viewfeedback")
	public String viewFeedback(Model model, HttpSession session) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		List<Response> feed = rrepo.findByResponsetype("feedback");
		model.addAttribute("feed", feed);
		model.addAttribute("activeTab", "feedback");
		return "admin/viewfeedback";
	}

	@GetMapping("/admin/viewcomplaint")
	public String viewComplaint(Model model, HttpSession session) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		List<Response> comp = rrepo.findByResponsetype("complaint");
		model.addAttribute("comp", comp);
		model.addAttribute("activeTab", "complaints");
		return "admin/viewcomplaint";
	}

	@GetMapping("/admin/deletecomplaint")
	public String deleteComplaint(HttpSession session, @RequestParam("id") int id, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		Optional<Response> rOpt = rrepo.findById(id);
		if (rOpt.isPresent()) {
			rrepo.delete(rOpt.get());
			attrib.addFlashAttribute("msg", "Feedback/Complaint removed successfully.");
		}
		return "redirect:/admin/viewcomplaint";
	}

	// ==================== PASSWORD & LOGOUT ====================
	@GetMapping("/admin/changeadminpwd")
	public String changeAdminPassword(HttpSession session, Model model) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}
		model.addAttribute("activeTab", "security");
		return "admin/changeadminpwd";
	}

	@PostMapping("/admin/changeadminpwd")
	public String changeAdminPwd(HttpSession session, HttpServletRequest request, RedirectAttributes attrib) {
		if (!isAuthorized(session)) {
			return "redirect:/adminlogin";
		}

		String oldpassword = request.getParameter("oldpassword");
		String newpassword = request.getParameter("newpassword");
		String confirmpassword = request.getParameter("confirmpassword");

		if (newpassword == null || !newpassword.equals(confirmpassword)) {
			attrib.addFlashAttribute("msg", "New password and Confirm password do not match.");
			return "redirect:/admin/changeadminpwd";
		}

		AdminInfo admin = (AdminInfo) session.getAttribute("admin");
		if (admin != null) {
			Optional<AdminInfo> dbAdmin = airepo.findById(admin.getAdminid());
			if (dbAdmin.isPresent()) {
				if (!SecurityUtil.checkPassword(oldpassword, dbAdmin.get().getPassword())) {
					attrib.addFlashAttribute("msg", "Old password does not match.");
					return "redirect:/admin/changeadminpwd";
				}
				dbAdmin.get().setPassword(SecurityUtil.hashPassword(newpassword));
				airepo.save(dbAdmin.get());
				attrib.addFlashAttribute("msg", "Password updated successfully! Please login with your new password.");
				session.invalidate();
				return "redirect:/adminlogin";
			}
		}

		User user = (User) session.getAttribute("user");
		if (user != null) {
			Optional<User> dbUser = urepo.findById(user.getUserid());
			if (dbUser.isPresent()) {
				if (!SecurityUtil.checkPassword(oldpassword, dbUser.get().getPassword())) {
					attrib.addFlashAttribute("msg", "Old password does not match.");
					return "redirect:/admin/changeadminpwd";
				}
				dbUser.get().setPassword(SecurityUtil.hashPassword(newpassword));
				urepo.save(dbUser.get());
				attrib.addFlashAttribute("msg", "Password updated successfully! Please login again.");
				session.invalidate();
				return "redirect:/adminlogin";
			}
		}

		attrib.addFlashAttribute("msg", "Failed to update password.");
		return "redirect:/admin/changeadminpwd";
	}

	@GetMapping("/admin/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/adminlogin";
	}
}
