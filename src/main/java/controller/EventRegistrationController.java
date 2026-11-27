package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dto.dtoRequest.EventRegistrationRequest;
import exceptions.BusinessException;
import security.CurrentUser;
import service.IEventRegistrationService;

@Controller
public class EventRegistrationController {

	private final IEventRegistrationService registrationService;
	private final CurrentUser currentUser;

	@Autowired
	public EventRegistrationController(IEventRegistrationService registrationService, CurrentUser currentUser) {
		this.registrationService = registrationService;
		this.currentUser = currentUser;
	}

	// ---------- member pages ----------

	// POST /events/{eventId}/register - "I want to join this event"
	@PostMapping("/events/{eventId}/register")
	public String register(@PathVariable("eventId") long eventId, RedirectAttributes redirectAttributes) {
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		try {
			EventRegistrationRequest request = new EventRegistrationRequest(eventId);
			registrationService.register(currentUser.getProfileId(), request);
			redirectAttributes.addFlashAttribute("message", "Demande d'inscription envoyée");
		} catch (BusinessException e) {
			// already registered, event full, event already over...
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/events/" + eventId;
	}

	// GET /registrations/mine - my registrations
	@GetMapping("/registrations/mine")
	public String myRegistrations(Model model) {
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		model.addAttribute("registrations", registrationService.getRegistrationsByProfile(currentUser.getProfileId()));
		return "registrations/mine";
	}

	// POST /registrations/{id}/cancel - cancel one of my registrations
	@PostMapping("/registrations/{id}/cancel")
	public String cancel(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		try {
			registrationService.cancel(id, currentUser.getProfileId());
			redirectAttributes.addFlashAttribute("message", "Inscription annulée");
		} catch (BusinessException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/registrations/mine";
	}

	// ---------- admin pages (secured by /admin/** in SecurityConfig) ----------

	// GET /admin/registrations - pending requests
	@GetMapping("/admin/registrations")
	public String pendingRegistrations(Model model) {
		model.addAttribute("registrations", registrationService.getPendingRegistrations());
		return "admin/registrations";
	}

	// POST /admin/registrations/{id}/approve
	@PostMapping("/admin/registrations/{id}/approve")
	public String approve(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
		try {
			registrationService.approve(id);
			redirectAttributes.addFlashAttribute("message", "Inscription approuvée");
		} catch (BusinessException e) {
			// event full, already approved, cancelled...
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/registrations";
	}
}
