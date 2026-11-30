package com.example.hrms.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.hrms.model.AppliedJob;
import com.example.hrms.model.JobInfo;
import com.example.hrms.model.User;
import com.example.hrms.repo.AppliedJobRepo;
import com.example.hrms.repo.CompanyNoticeRepo;
import com.example.hrms.repo.JobInfoRepo;
import com.example.hrms.repo.UserRepo;

import jakarta.servlet.http.HttpSession;

@Controller
public class JobseekerController {

	@Autowired
	private UserRepo urepo;

	@Autowired
	private JobInfoRepo jrepo;

	@Autowired
	private AppliedJobRepo ajrepo;

	@Autowired
	private CompanyNoticeRepo noticeRepo;

	private User getLoggedInUser(HttpSession session) {
		return (User) session.getAttribute("user");
	}

	@GetMapping("/jobseeker/dashboard")
	public String jobseekerDashboard(HttpSession session, Model model) {
		User user = getLoggedInUser(session);
		if (user == null) {
			return "redirect:/login";
		}

		// Refresh user from database
		user = urepo.findById(user.getUserid()).orElse(user);
		session.setAttribute("user", user);

		// 1. My Applications
		List<AppliedJob> userApplications = ajrepo.findByEmailaddressOrderByIdDesc(user.getEmailaddress());
		model.addAttribute("recentApplications", userApplications.size() > 5 ? userApplications.subList(0, 5) : userApplications);
		model.addAttribute("appliedJobsCount", userApplications.size());

		// Count statuses
		long shortlistedCount = userApplications.stream()
				.filter(a -> "Shortlist".equalsIgnoreCase(a.getStatus()) || "Select".equalsIgnoreCase(a.getStatus()) || "Interview".equalsIgnoreCase(a.getStatus()))
				.count();
		model.addAttribute("shortlistedCount", shortlistedCount);

		// 2. Open Vacancies / Recommendations
		List<JobInfo> openJobs = jrepo.findAllByOrderByIdDesc();
		model.addAttribute("openJobs", openJobs.size() > 4 ? openJobs.subList(0, 4) : openJobs);
		model.addAttribute("openJobsCount", openJobs.size());

		// 3. Profile Completeness Calculation
		int profileScore = 20; // Base score for registration
		if (user.getContactno() != null && !user.getContactno().trim().isEmpty()) profileScore += 20;
		if (user.getQualification() != null && !user.getQualification().trim().isEmpty()) profileScore += 20;
		if (user.getExperience() != null && !user.getExperience().trim().isEmpty()) profileScore += 20;
		if (user.getKeyskill() != null && !user.getKeyskill().trim().isEmpty()) profileScore += 20;
		model.addAttribute("profileScore", profileScore);

		// 4. Company Bulletins
		model.addAttribute("notices", noticeRepo.findTop5ByOrderByIdDesc());

		model.addAttribute("todayDateFormatted", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));
		model.addAttribute("user", user);
		model.addAttribute("activeTab", "dashboard");

		return "jobseeker/dashboard";
	}

	@GetMapping("/jobseeker/jobs")
	public String exploreJobs() {
		return "redirect:/user/viewjobs";
	}

	@GetMapping("/jobseeker/applications")
	public String myApplications() {
		return "redirect:/user/myapplications";
	}
}
