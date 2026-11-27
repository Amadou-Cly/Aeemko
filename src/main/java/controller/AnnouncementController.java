package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import dto.dtoRequest.AnnouncementRequest;
import jakarta.validation.Valid;
import security.CurrentUser;
import service.IAnnouncementService;
import service.IEventService;

@Controller
public class AnnouncementController {

	private final IAnnouncementService announcementService;
	private final IEventService eventService;
	private final CurrentUser currentUser;

	@Autowired
	public AnnouncementController(IAnnouncementService announcementService, IEventService eventService,
			CurrentUser currentUser) {
		this.announcementService = announcementService;
		this.eventService = eventService;
		this.currentUser = currentUser;
	}

	// ---------- member page ----------

	// GET /announcements - most recent first
	@GetMapping("/announcements")
	public String listAnnouncements(Model model) {
		model.addAttribute("announcements", announcementService.getAllAnnouncements());
		return "announcements/list";
	}

	// ---------- admin pages (secured by /admin/** in SecurityConfig) ----------

	// GET /admin/announcements/new
	@GetMapping("/admin/announcements/new")
	public String showCreateForm(Model model) {
		model.addAttribute("announcementRequest", new AnnouncementRequest());
		prepareForm(model, "Créer une annonce", "/admin/announcements");
		return "announcements/form";
	}

	// POST /admin/announcements
	@PostMapping("/admin/announcements")
	public String createAnnouncement(@Valid @ModelAttribute("announcementRequest") AnnouncementRequest request,
			BindingResult result, Model model) {

		if (result.hasErrors()) {
			prepareForm(model, "Créer une annonce", "/admin/announcements");
			return "announcements/form";
		}

		// the author is the logged-in member, so he needs a profile
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		announcementService.createAnnouncement(request, currentUser.getProfileId());
		return "redirect:/announcements";
	}

	// GET /admin/announcements/{id}/edit
	@GetMapping("/admin/announcements/{id}/edit")
	public String showEditForm(@PathVariable("id") long id, Model model) {
		model.addAttribute("announcementRequest", announcementService.getAnnouncementRequest(id));
		prepareForm(model, "Modifier l'annonce", "/admin/announcements/" + id + "/update");
		return "announcements/form";
	}

	// POST /admin/announcements/{id}/update
	@PostMapping("/admin/announcements/{id}/update")
	public String updateAnnouncement(@PathVariable("id") long id,
			@Valid @ModelAttribute("announcementRequest") AnnouncementRequest request,
			BindingResult result, Model model) {

		if (result.hasErrors()) {
			prepareForm(model, "Modifier l'annonce", "/admin/announcements/" + id + "/update");
			return "announcements/form";
		}

		announcementService.updateAnnouncement(id, request);
		return "redirect:/announcements";
	}

	// POST /admin/announcements/{id}/delete
	@PostMapping("/admin/announcements/{id}/delete")
	public String deleteAnnouncement(@PathVariable("id") long id) {
		announcementService.deleteAnnouncement(id);
		return "redirect:/announcements";
	}

	// ---------- helper ----------

	// the form needs the events for the "linked event" dropdown
	private void prepareForm(Model model, String pageTitle, String formAction) {
		model.addAttribute("pageTitle", pageTitle);
		model.addAttribute("formAction", formAction);
		model.addAttribute("events", eventService.getAllEvents());
	}
}
