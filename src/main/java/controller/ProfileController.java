package controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dto.dtoRequest.ProfileRequest;
import dto.dtoResponse.ProfileResponse;
import exceptions.BusinessException;
import jakarta.validation.Valid;
import model.Activity;
import model.Position;
import model.Status;
import security.CurrentUser;
import service.IProfileService;

@Controller
public class ProfileController {

	private final IProfileService profileService;
	private final CurrentUser currentUser;

	@Autowired
	public ProfileController(IProfileService profileService, CurrentUser currentUser) {
		this.profileService = profileService;
		this.currentUser = currentUser;
	}

	// available in every page of this controller (for the activity dropdown)
	@ModelAttribute("activities")
	public Activity[] activities() {
		return Activity.values();
	}

	// ---------- member pages ----------

	// GET /profiles - member list (public data only), optional ?name=
	@GetMapping("/profiles")
	public String listProfiles(@RequestParam(value = "name", required = false) String name, Model model) {
		List<ProfileResponse> profiles;

		if (name == null || name.isBlank()) {
			profiles = profileService.getAllProfiles();
		} else {
			profiles = profileService.searchByName(name);
		}

		model.addAttribute("profiles", profiles);
		model.addAttribute("search", name);
		return "profiles/list";
	}

	// GET /profiles/me - my own profile
	@GetMapping("/profiles/me")
	public String showMyProfile(Model model) {
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		model.addAttribute("profile", profileService.getProfileByUserId(currentUser.getUserId()));
		return "profiles/detail";
	}

	// GET /profiles/new - create my profile
	@GetMapping("/profiles/new")
	public String showCreateForm(Model model) {
		if (currentUser.hasProfile()) {
			return "redirect:/profiles/me";
		}

		model.addAttribute("profileRequest", new ProfileRequest());
		prepareForm(model, "Créer mon profil", "/profiles");
		return "profiles/form";
	}

	// POST /profiles - save my new profile
	@PostMapping("/profiles")
	public String createProfile(@Valid @ModelAttribute("profileRequest") ProfileRequest request,
			BindingResult result, Model model) {

		if (result.hasErrors()) {
			prepareForm(model, "Créer mon profil", "/profiles");
			return "profiles/form";
		}

		try {
			profileService.createProfile(currentUser.getUserId(), request);
		} catch (BusinessException e) {
			result.reject("profile.error", e.getMessage());
			prepareForm(model, "Créer mon profil", "/profiles");
			return "profiles/form";
		}

		return "redirect:/profiles/me";
	}

	// GET /profiles/edit - edit my profile
	@GetMapping("/profiles/edit")
	public String showEditForm(Model model) {
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		model.addAttribute("profileRequest", profileService.getProfileRequest(currentUser.getProfileId()));
		prepareForm(model, "Modifier mon profil", "/profiles/update");
		return "profiles/form";
	}

	// POST /profiles/update - save the changes to my profile
	@PostMapping("/profiles/update")
	public String updateProfile(@Valid @ModelAttribute("profileRequest") ProfileRequest request,
			BindingResult result, Model model) {

		if (result.hasErrors()) {
			prepareForm(model, "Modifier mon profil", "/profiles/update");
			return "profiles/form";
		}

		profileService.updateProfile(currentUser.getProfileId(), request);
		return "redirect:/profiles/me";
	}

	// ---------- admin pages (secured by /admin/** in SecurityConfig) ----------

	// GET /admin/profiles - all members with status/position controls
	@GetMapping("/admin/profiles")
	public String manageProfiles(Model model) {
		model.addAttribute("profiles", profileService.getAllProfiles());
		model.addAttribute("statuses", Status.values());
		model.addAttribute("positions", Position.values());
		return "admin/profiles";
	}

	// POST /admin/profiles/{id}/status
	@PostMapping("/admin/profiles/{id}/status")
	public String changeStatus(@PathVariable("id") long id, @RequestParam("status") Status status) {
		profileService.changeStatus(id, status);
		return "redirect:/admin/profiles";
	}

	// POST /admin/profiles/{id}/position
	@PostMapping("/admin/profiles/{id}/position")
	public String changePosition(@PathVariable("id") long id, @RequestParam("position") Position position) {
		profileService.changePosition(id, position);
		return "redirect:/admin/profiles";
	}

	// ---------- helper ----------

	private void prepareForm(Model model, String pageTitle, String formAction) {
		model.addAttribute("pageTitle", pageTitle);
		model.addAttribute("formAction", formAction);
	}
}
