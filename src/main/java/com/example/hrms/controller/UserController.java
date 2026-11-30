package com.example.hrms.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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

import com.example.hrms.dto.ResponseDto;
import com.example.hrms.model.AppliedJob;
import com.example.hrms.model.Attendance;
import com.example.hrms.model.JobInfo;
import com.example.hrms.model.LeaveRequest;
import com.example.hrms.model.Response;
import com.example.hrms.model.User;
import com.example.hrms.repo.AppliedJobRepo;
import com.example.hrms.repo.AttendanceRepo;
import com.example.hrms.repo.CompanyNoticeRepo;
import com.example.hrms.repo.JobInfoRepo;
import com.example.hrms.repo.LeaveRequestRepo;
import com.example.hrms.repo.ResponseRepo;
import com.example.hrms.repo.UserRepo;
import com.example.hrms.util.SecurityUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

	@Autowired
	private JobInfoRepo jrepo;

	@Autowired
	private UserRepo urepo;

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

	private User getLoggedInUser(HttpSession session) {
		return (User) session.getAttribute("user");
	}

	private boolean isEmployeeOrAdmin(User user) {
		if (user == null) return false;
		String role = user.getRole();
		return "ROLE_EMPLOYEE".equals(role) || "ROLE_ADMIN".equals(role) || "ROLE_HR".equals(role);
	}

	private void populateLeaveBalances(int userId, Model model) {
		List<LeaveRequest> approvedLeaves = leaveRepo.findByUserIdAndStatus(userId, "APPROVED");
		int casualUsed = 0;
		int sickUsed = 0;
		int earnedUsed = 0;
		for (LeaveRequest lr : approvedLeaves) {
			String type = lr.getLeaveType() != null ? lr.getLeaveType().toLowerCase() : "";
			if (type.contains("casual")) {
				casualUsed += lr.getTotalDays();
			} else if (type.contains("sick")) {
				sickUsed += lr.getTotalDays();
			} else {
				earnedUsed += lr.getTotalDays();
			}
		}
		int casualAvailable = Math.max(0, 12 - casualUsed);
		int sickAvailable = Math.max(0, 10 - sickUsed);
		int earnedAvailable = Math.max(0, 15 - earnedUsed);

		model.addAttribute("casualUsed", casualUsed);
		model.addAttribute("casualAvailable", casualAvailable);
		model.addAttribute("sickUsed", sickUsed);
		model.addAttribute("sickAvailable", sickAvailable);
		model.addAttribute("earnedUsed", earnedUsed);
		model.addAttribute("earnedAvailable", earnedAvailable);
	}

	// ==================== DASHBOARD ====================
	@GetMapping("/user/userdash")
	public String userDashboard(HttpSession session, Model model) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		// Refresh user from DB
		user = urepo.findById(user.getUserid()).orElse(user);
		session.setAttribute("user", user);

		// If user is a jobseeker, direct them to candidate dashboard
		if ("ROLE_JOBSEEKER".equals(user.getRole())) {
			return "redirect:/jobseeker/dashboard";
		}

		String today = LocalDate.now().toString();

		// Today's attendance
		Optional<Attendance> todayAtt = attendanceRepo.findByUserIdAndDate(user.getUserid(), today);
		model.addAttribute("todayAttendance", todayAtt.orElse(null));

		// Leaves stats
		model.addAttribute("pendingLeaves", leaveRepo.countByUserIdAndStatus(user.getUserid(), "PENDING"));
		model.addAttribute("approvedLeaves", leaveRepo.countByUserIdAndStatus(user.getUserid(), "APPROVED"));

		// Dynamic DB-backed leave balances
		populateLeaveBalances(user.getUserid(), model);

		// Recent leaves
		List<LeaveRequest> userLeaves = leaveRepo.findByUserIdOrderByAppliedDateDesc(user.getUserid());
		model.addAttribute("recentLeaves", userLeaves.size() > 5 ? userLeaves.subList(0, 5) : userLeaves);

		// Company notices
		model.addAttribute("notices", noticeRepo.findTop5ByOrderByIdDesc());

		// Applied jobs count
		model.addAttribute("appliedJobsCount",
				ajrepo.findByEmailaddressOrderByIdDesc(user.getEmailaddress()).size());

		model.addAttribute("todayDateFormatted",
				LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));
		model.addAttribute("user", user);
		model.addAttribute("activeTab", "dashboard");

		return "user/userdash";
	}

	// ==================== ATTENDANCE MODULE ====================
	@GetMapping("/user/attendance")
	public String viewAttendance(HttpSession session, Model model, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		// Security: Restrict attendance to onboarded organization employees
		if (!isEmployeeOrAdmin(user)) {
			attrib.addFlashAttribute("error", "Access restricted. Attendance logging is available exclusively to active organization employees.");
			return "redirect:/jobseeker/dashboard";
		}

		String today = LocalDate.now().toString();
		Optional<Attendance> todayAtt = attendanceRepo.findByUserIdAndDate(user.getUserid(), today);

		List<Attendance> history = attendanceRepo.findByUserIdOrderByDateDesc(user.getUserid());

		model.addAttribute("todayAttendance", todayAtt.orElse(null));
		model.addAttribute("attendanceHistory", history);
		model.addAttribute("todayDate", today);
		model.addAttribute("activeTab", "attendance");

		return "user/attendance";
	}

	@PostMapping("/user/attendance/checkin")
	public String checkIn(HttpSession session, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		if (!isEmployeeOrAdmin(user)) {
			attrib.addFlashAttribute("error", "Access restricted. Only active employees may clock in.");
			return "redirect:/jobseeker/dashboard";
		}

		String today = LocalDate.now().toString();
		Optional<Attendance> existing = attendanceRepo.findByUserIdAndDate(user.getUserid(), today);

		if (existing.isPresent()) {
			attrib.addFlashAttribute("error", "You have already clocked in today at " + existing.get().getCheckInTime());
		} else {
			Attendance att = new Attendance();
			att.setUserId(user.getUserid());
			att.setEmployeeName(user.getName());
			att.setEmployeeEmail(user.getEmailaddress());
			att.setDepartment(user.getDepartment());
			att.setDate(today);
			att.setCheckInTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
			att.setStatus("PRESENT");
			att.setRemarks("Self Check-in");
			attendanceRepo.save(att);
			attrib.addFlashAttribute("msg", "Clocked in successfully at " + att.getCheckInTime());
		}
		return "redirect:/user/attendance";
	}

	@PostMapping("/user/attendance/checkout")
	public String checkOut(HttpSession session, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		if (!isEmployeeOrAdmin(user)) {
			attrib.addFlashAttribute("error", "Access restricted. Only active employees may clock out.");
			return "redirect:/jobseeker/dashboard";
		}

		String today = LocalDate.now().toString();
		Optional<Attendance> existing = attendanceRepo.findByUserIdAndDate(user.getUserid(), today);

		if (existing.isEmpty()) {
			attrib.addFlashAttribute("error", "You must clock in first before clocking out.");
		} else {
			Attendance att = existing.get();
			if (att.getCheckOutTime() != null) {
				attrib.addFlashAttribute("error", "You have already clocked out today at " + att.getCheckOutTime());
			} else {
				att.setCheckOutTime(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
				attendanceRepo.save(att);
				attrib.addFlashAttribute("msg", "Clocked out successfully at " + att.getCheckOutTime());
			}
		}
		return "redirect:/user/attendance";
	}

	// ==================== LEAVE MANAGEMENT ====================
	@GetMapping("/user/leaves")
	public String viewMyLeaves(HttpSession session, Model model, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		if (!isEmployeeOrAdmin(user)) {
			attrib.addFlashAttribute("error", "Access restricted. Leave management is exclusively available to active organization employees.");
			return "redirect:/jobseeker/dashboard";
		}

		List<LeaveRequest> myLeaves = leaveRepo.findByUserIdOrderByAppliedDateDesc(user.getUserid());
		model.addAttribute("myLeaves", myLeaves);
		model.addAttribute("leaveDto", new LeaveRequest());
		populateLeaveBalances(user.getUserid(), model);
		model.addAttribute("activeTab", "leaves");

		return "user/leaves";
	}

	@PostMapping("/user/leaves/apply")
	public String applyLeave(@ModelAttribute LeaveRequest leaveReq, HttpSession session, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		if (!isEmployeeOrAdmin(user)) {
			attrib.addFlashAttribute("error", "Access restricted. Only active employees may apply for leave.");
			return "redirect:/jobseeker/dashboard";
		}

		try {
			LocalDate start = LocalDate.parse(leaveReq.getStartDate());
			LocalDate end = LocalDate.parse(leaveReq.getEndDate());

			if (end.isBefore(start)) {
				attrib.addFlashAttribute("error", "End date cannot be earlier than start date.");
				return "redirect:/user/leaves";
			}

			if (start.isBefore(LocalDate.now().minusDays(30))) {
				attrib.addFlashAttribute("error", "Leave requests cannot be submitted for dates older than 30 days.");
				return "redirect:/user/leaves";
			}

			int days = (int) ChronoUnit.DAYS.between(start, end) + 1;

			// Verify dynamic balance against annual quota
			List<LeaveRequest> approvedLeaves = leaveRepo.findByUserIdAndStatus(user.getUserid(), "APPROVED");
			int casualUsed = 0;
			int sickUsed = 0;
			int earnedUsed = 0;
			for (LeaveRequest lr : approvedLeaves) {
				String type = lr.getLeaveType() != null ? lr.getLeaveType().toLowerCase() : "";
				if (type.contains("casual")) casualUsed += lr.getTotalDays();
				else if (type.contains("sick")) sickUsed += lr.getTotalDays();
				else earnedUsed += lr.getTotalDays();
			}

			String requestedType = leaveReq.getLeaveType() != null ? leaveReq.getLeaveType().toLowerCase() : "";
			if (requestedType.contains("casual") && (casualUsed + days > 12)) {
				attrib.addFlashAttribute("error", "Insufficient Casual Leave balance! You have " + Math.max(0, 12 - casualUsed) + " days available, but requested " + days + " days.");
				return "redirect:/user/leaves";
			} else if (requestedType.contains("sick") && (sickUsed + days > 10)) {
				attrib.addFlashAttribute("error", "Insufficient Sick Leave balance! You have " + Math.max(0, 10 - sickUsed) + " days available, but requested " + days + " days.");
				return "redirect:/user/leaves";
			} else if (!requestedType.contains("casual") && !requestedType.contains("sick") && (earnedUsed + days > 15)) {
				attrib.addFlashAttribute("error", "Insufficient Earned Leave balance! You have " + Math.max(0, 15 - earnedUsed) + " days available, but requested " + days + " days.");
				return "redirect:/user/leaves";
			}

			LeaveRequest req = new LeaveRequest();
			req.setUserId(user.getUserid());
			req.setEmployeeName(user.getName());
			req.setEmployeeEmail(user.getEmailaddress());
			req.setDepartment(user.getDepartment());
			req.setLeaveType(leaveReq.getLeaveType());
			req.setStartDate(leaveReq.getStartDate());
			req.setEndDate(leaveReq.getEndDate());
			req.setTotalDays(days);
			req.setReason(leaveReq.getReason());
			req.setAppliedDate(LocalDate.now().toString());
			req.setStatus("PENDING");

			leaveRepo.save(req);
			attrib.addFlashAttribute("msg", "Leave application submitted successfully for " + days + " day(s).");
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Invalid dates or error applying for leave: " + e.getMessage());
		}
		return "redirect:/user/leaves";
	}

	// ==================== RECRUITMENT / JOBS ====================
	@GetMapping("/user/viewjobs")
	public String viewJobs(HttpSession session, Model model) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}
		List<JobInfo> jinfo = jrepo.findAllByOrderByIdDesc();
		model.addAttribute("jinfo", jinfo);
		model.addAttribute("activeTab", "jobs");
		return "user/viewjobs";
	}

	@GetMapping({"/user/applyjob/{id}", "/user/apply/{id}"})
	public String applyJob(@PathVariable("id") int id, HttpSession session, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		String emailaddress = user.getEmailaddress();
		if (ajrepo.existsByJobidAndEmailaddress(id, emailaddress)) {
			attrib.addFlashAttribute("error", "You have already submitted an application for this vacancy.");
			return "redirect:/user/viewjobs";
		}

		Optional<JobInfo> jiOpt = jrepo.findById(id);
		if (jiOpt.isEmpty()) {
			attrib.addFlashAttribute("error", "Job opening not found.");
			return "redirect:/user/viewjobs";
		}

		JobInfo ji = jiOpt.get();

		// Check deadline validation
		if (ji.getLastdate() != null && !ji.getLastdate().trim().isEmpty()) {
			try {
				LocalDate deadline = LocalDate.parse(ji.getLastdate().trim());
				if (deadline.isBefore(LocalDate.now())) {
					attrib.addFlashAttribute("error", "Applications for '" + ji.getTitle() + "' closed on " + ji.getLastdate() + ".");
					return "redirect:/user/viewjobs";
				}
			} catch (Exception ignored) {
			}
		}

		AppliedJob aj = new AppliedJob();
		aj.setJobid(ji.getId());
		aj.setTitle(ji.getTitle());
		aj.setDescription(ji.getDescription());
		aj.setName(user.getName());
		aj.setContactno(user.getContactno());
		aj.setEmailaddress(user.getEmailaddress());
		aj.setQualification(user.getQualification());
		aj.setExperience(user.getExperience());
		aj.setKeyskill(user.getKeyskill());
		aj.setApplieddate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
		aj.setStatus("APPLIED");

		try {
			ajrepo.save(aj);
			attrib.addFlashAttribute("msg", "Application submitted successfully for " + ji.getTitle() + ".");
			return "redirect:/user/myapplications";
		} catch (Exception ex) {
			attrib.addFlashAttribute("error", "Failed to submit application: " + ex.getMessage());
			return "redirect:/user/viewjobs";
		}
	}


	@GetMapping("/user/myapplications")
	public String myApplications(HttpSession session, Model model) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}
		List<AppliedJob> apps = ajrepo.findByEmailaddressOrderByIdDesc(user.getEmailaddress());
		model.addAttribute("myApplications", apps);
		model.addAttribute("activeTab", "applications");
		return "user/myapplications";
	}

	// ==================== COMPANY NOTICES ====================
	@GetMapping("/user/events")
	public String viewEvents(HttpSession session, Model model) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}
		model.addAttribute("notices", noticeRepo.findAllByOrderByIdDesc());
		model.addAttribute("activeTab", "events");
		return "user/events";
	}

	// ==================== RESPONSES & FEEDBACK ====================
	@GetMapping("/user/giveresponse")
	public String showGiveResponse(Model model, HttpSession session) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}
		ResponseDto rdto = new ResponseDto();
		model.addAttribute("rdto", rdto);
		model.addAttribute("activeTab", "feedback");
		return "user/giveresponse";
	}

	@PostMapping("/user/giveresponse")
	public String giveResponse(HttpSession session, @ModelAttribute ResponseDto rdto, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}
		try {
			Response response = new Response();
			response.setResponsetype(rdto.getResponsetype());
			response.setSubject(rdto.getSubject());
			response.setResponsetext(rdto.getResponsetext());
			response.setPostdate(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
			response.setName(user.getName());
			response.setContactno(user.getContactno());
			rrepo.save(response);
			attrib.addFlashAttribute("msg", "Your " + rdto.getResponsetype() + " has been submitted to HR.");
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to submit response.");
		}
		return "redirect:/user/giveresponse";
	}

	// ==================== PROFILE ====================
	@GetMapping("/user/viewprofile")
	public String viewProfile(HttpSession session, Model model) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}
		// Refresh from DB
		user = urepo.findById(user.getUserid()).orElse(user);
		model.addAttribute("user", user);
		model.addAttribute("activeTab", "profile");
		return "user/viewprofile";
	}

	@PostMapping("/user/editprofile")
	public String editProfile(@ModelAttribute User updatedUser, HttpSession session, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		try {
			User dbUser = urepo.findById(user.getUserid()).orElse(null);
			if (dbUser != null) {
				dbUser.setName(updatedUser.getName());
				dbUser.setContactno(updatedUser.getContactno());
				dbUser.setGender(updatedUser.getGender());
				dbUser.setQualification(updatedUser.getQualification());
				dbUser.setExperience(updatedUser.getExperience());
				dbUser.setKeyskill(updatedUser.getKeyskill());
				dbUser.setAddress(updatedUser.getAddress());
				urepo.save(dbUser);
				session.setAttribute("user", dbUser);
				session.setAttribute("userName", dbUser.getName());
				attrib.addFlashAttribute("msg", "Profile updated successfully!");
			}
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
		}
		return "redirect:/user/viewprofile";
	}

	// ==================== PASSWORD & LOGOUT ====================
	@GetMapping("/user/changepwd")
	public String changepwd(HttpSession session, Model model) {
		if (getLoggedInUser(session) == null) {
			return "redirect:/login";
		}
		model.addAttribute("activeTab", "security");
		return "user/changepwd";
	}

	@PostMapping("/user/changepwd")
	public String changepwd(HttpSession session, HttpServletRequest request, RedirectAttributes attrib) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		String oldpassword = request.getParameter("oldpassword");
		String newpassword = request.getParameter("newpassword");
		String confirmpassword = request.getParameter("confirmpassword");

		if (newpassword == null || !newpassword.equals(confirmpassword)) {
			attrib.addFlashAttribute("msg", "New password and Confirm password do not match.");
			return "redirect:/user/changepwd";
		}

		Optional<User> dbUser = urepo.findById(user.getUserid());
		if (dbUser.isPresent()) {
			if (!SecurityUtil.checkPassword(oldpassword, dbUser.get().getPassword())) {
				attrib.addFlashAttribute("msg", "Current password does not match.");
				return "redirect:/user/changepwd";
			}
			dbUser.get().setPassword(SecurityUtil.hashPassword(newpassword));
			urepo.save(dbUser.get());
			attrib.addFlashAttribute("msg", "Password changed successfully! Please login again.");
			session.invalidate();
			return "redirect:/login";
		}

		attrib.addFlashAttribute("msg", "User not found.");
		return "redirect:/user/changepwd";
	}

	@GetMapping("/user/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
}
