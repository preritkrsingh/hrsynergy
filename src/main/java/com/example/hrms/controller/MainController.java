package com.example.hrms.controller;

import java.util.List;
import java.util.Optional;

import com.example.hrms.model.JobInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.hrms.dto.AdminInfoDto;
import com.example.hrms.dto.EnquiryDto;
import com.example.hrms.dto.UserDto;
import com.example.hrms.model.AdminInfo;
import com.example.hrms.model.Enquiry;
import com.example.hrms.model.User;
import com.example.hrms.repo.AdminInfoRepo;
import com.example.hrms.repo.CompanyNoticeRepo;
import com.example.hrms.repo.EnquiryRepo;
import com.example.hrms.repo.JobInfoRepo;
import com.example.hrms.repo.UserRepo;
import com.example.hrms.util.SecurityUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {

	@Autowired
	private EnquiryRepo erepo;

	@Autowired
	private UserRepo urepo;

	@Autowired
	private AdminInfoRepo airepo;

	@Autowired
	private JobInfoRepo jrepo;

	@Autowired
	private CompanyNoticeRepo noticeRepo;

	@GetMapping("/")
	public String showIndex(Model model) {
		model.addAttribute("recentJobs", jrepo.findAll());
		model.addAttribute("notices", noticeRepo.findTop5ByOrderByIdDesc());
		return "index";
	}

	@GetMapping("/aboutus")
	public String showAboutUs() {
		return "aboutus";
	}

	@GetMapping("/jobspage")
	public String showJobsPage(Model model) {
		List<JobInfo> jobs = jrepo.findAll();
		model.addAttribute("jobs", jobs);
		model.addAttribute("jinfo", jobs);
		return "jobspage";
	}

	@GetMapping("/joinuspage")
	public String showJoinUsPage() {
		return "redirect:/jobspage";
	}

	@GetMapping("/registration")
	public String showRegistration(Model model) {
		UserDto udto = new UserDto();
		model.addAttribute("udto", udto);
		return "registration";
	}

	@GetMapping("/login")
	public String showLogin(HttpSession session) {
		if (session.getAttribute("user") != null) {
			return "redirect:/user/userdash";
		}
		if (session.getAttribute("admin") != null) {
			return "redirect:/admin/admindashboard";
		}
		return "login";
	}

	@GetMapping("/contactus")
	public String showContactUs(Model model) {
		EnquiryDto edto = new EnquiryDto();
		model.addAttribute("edto", edto);
		return "contactus";
	}

	@PostMapping("/contactus")
	public String saveEnquiry(@ModelAttribute EnquiryDto edto, RedirectAttributes attrib) {
		if (edto.getName() == null || edto.getName().trim().isEmpty()) {
			attrib.addFlashAttribute("error", "Your full name is required.");
			return "redirect:/contactus";
		}
		if (edto.getEmailaddress() == null || !edto.getEmailaddress().contains("@")) {
			attrib.addFlashAttribute("error", "Please provide a valid email address.");
			return "redirect:/contactus";
		}
		if (edto.getEnquirytext() == null || edto.getEnquirytext().trim().isEmpty()) {
			attrib.addFlashAttribute("error", "Enquiry message cannot be blank.");
			return "redirect:/contactus";
		}

		try {
			Enquiry enq = new Enquiry();
			enq.setName(edto.getName().trim());
			enq.setAddress(edto.getAddress());
			enq.setContactno(edto.getContactno());
			enq.setEmailaddress(edto.getEmailaddress().trim().toLowerCase());
			enq.setEnquirytext(edto.getEnquirytext().trim());
			erepo.save(enq);
			attrib.addFlashAttribute("msg", "Thank you! Your enquiry has been received by HR Operations.");
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Failed to submit enquiry. Please try again.");
		}
		return "redirect:/contactus";
	}

	@PostMapping("/registration")
	public String saveJobSeeker(@ModelAttribute UserDto udto, RedirectAttributes attrib) {
		if (udto.getName() == null || udto.getName().trim().isEmpty()) {
			attrib.addFlashAttribute("error", "Full name is required.");
			return "redirect:/registration";
		}
		if (udto.getEmailaddress() == null || !udto.getEmailaddress().contains("@")) {
			attrib.addFlashAttribute("error", "A valid email address is required.");
			return "redirect:/registration";
		}
		String cleanEmail = udto.getEmailaddress().trim().toLowerCase();
		if (urepo.existsByEmailaddress(cleanEmail)) {
			attrib.addFlashAttribute("error", "An account with email '" + cleanEmail + "' already exists. Please login.");
			return "redirect:/registration";
		}
		if (udto.getPassword() == null || udto.getPassword().trim().length() < 6) {
			attrib.addFlashAttribute("error", "Password must be at least 6 characters in length.");
			return "redirect:/registration";
		}

		try {
			User user = new User();
			user.setName(udto.getName().trim());
			user.setGender(udto.getGender());
			user.setContactno(udto.getContactno());
			user.setEmailaddress(cleanEmail);
			user.setPassword(SecurityUtil.hashPassword(udto.getPassword().trim()));
			user.setQualification(udto.getQualification());
			user.setExperience(udto.getExperience());
			user.setKeyskill(udto.getKeyskill());
			user.setAddress(udto.getAddress());
			user.setRole("ROLE_JOBSEEKER");
			user.setStatus("ACTIVE");
			user.setDepartment("Candidate Pool");
			user.setDesignation("Job Candidate");
			user.setEmployeeCode("CAND-" + (100 + urepo.count() + 1));
			user.setJoiningDate(java.time.LocalDate.now().toString());
			urepo.save(user);
			attrib.addFlashAttribute("msg", "Registration successful! You can now log in to access the candidate portal.");
			return "redirect:/login";
		} catch (Exception e) {
			attrib.addFlashAttribute("error", "Registration failed: " + e.getMessage());
			return "redirect:/registration";
		}
	}

	@PostMapping("/login")
	public String showDashboard(@RequestParam String emailaddress, @RequestParam String password,
			HttpServletRequest request, HttpSession session, RedirectAttributes redirectAttributes) {

		String cleanEmail = emailaddress != null ? emailaddress.trim().toLowerCase() : "";

		// 1. Check User table
		Optional<User> userOpt = urepo.findByEmailaddress(cleanEmail);
		if (userOpt.isPresent()) {
			User user = userOpt.get();
			if (SecurityUtil.checkPassword(password, user.getPassword())) {
				// Prevent Session Fixation attack
				session.invalidate();
				session = request.getSession(true);

				session.setAttribute("user", user);
				session.setAttribute("userName", user.getName());
				session.setAttribute("userRole", user.getRole());

				if ("ROLE_ADMIN".equals(user.getRole()) || "ROLE_HR".equals(user.getRole())) {
					AdminInfo admin = new AdminInfo();
					admin.setAdminid(user.getEmailaddress());
					session.setAttribute("admin", admin);
					return "redirect:/admin/admindashboard";
				} else if ("ROLE_JOBSEEKER".equals(user.getRole())) {
					return "redirect:/jobseeker/dashboard";
				}
				return "redirect:/user/userdash";
			}
		}

		// 2. Check Admin table for legacy admin logins (e.g. username 'admin')
		Optional<AdminInfo> adminOpt = airepo.findById(emailaddress != null ? emailaddress.trim() : "");
		if (adminOpt.isPresent()) {
			AdminInfo admin = adminOpt.get();
			if (SecurityUtil.checkPassword(password, admin.getPassword())) {
				session.invalidate();
				session = request.getSession(true);

				session.setAttribute("admin", admin);
				session.setAttribute("userName", "Administrator");
				session.setAttribute("userRole", "ROLE_ADMIN");
				return "redirect:/admin/admindashboard";
			}
		}

		redirectAttributes.addFlashAttribute("msg", "Invalid credentials. Please verify your email and password.");
		return "redirect:/login";
	}

	@GetMapping("/adminlogin")
	public String showAdminLogin(Model model, HttpSession session) {
		if (session.getAttribute("admin") != null) {
			return "redirect:/admin/admindashboard";
		}
		AdminInfoDto aidto = new AdminInfoDto();
		model.addAttribute("aidto", aidto);
		return "adminlogin";
	}

	@PostMapping("/adminlogin")
	public String adminLogin(@ModelAttribute AdminInfoDto aidto, HttpServletRequest request,
			RedirectAttributes attrib, HttpSession session) {
		String adminid = aidto.getAdminid() != null ? aidto.getAdminid().trim() : "";
		String password = aidto.getPassword();

		// Check AdminInfo table
		Optional<AdminInfo> adminOpt = airepo.findById(adminid);
		if (adminOpt.isPresent() && SecurityUtil.checkPassword(password, adminOpt.get().getPassword())) {
			session.invalidate();
			session = request.getSession(true);

			session.setAttribute("admin", adminOpt.get());
			session.setAttribute("userName", "Admin (" + adminid + ")");
			session.setAttribute("userRole", "ROLE_ADMIN");
			return "redirect:/admin/admindashboard";
		}

		// Check User table for ROLE_ADMIN / ROLE_HR
		Optional<User> userOpt = urepo.findByEmailaddress(adminid.toLowerCase());
		if (userOpt.isPresent()) {
			User user = userOpt.get();
			if (("ROLE_ADMIN".equals(user.getRole()) || "ROLE_HR".equals(user.getRole()))
					&& SecurityUtil.checkPassword(password, user.getPassword())) {
				session.invalidate();
				session = request.getSession(true);

				AdminInfo admin = new AdminInfo();
				admin.setAdminid(user.getEmailaddress());
				session.setAttribute("admin", admin);
				session.setAttribute("user", user);
				session.setAttribute("userName", user.getName());
				session.setAttribute("userRole", user.getRole());
				return "redirect:/admin/admindashboard";
			}
		}

		attrib.addFlashAttribute("msg", "Invalid administrative credentials. Please verify your login details.");
		return "redirect:/adminlogin";
	}
}

