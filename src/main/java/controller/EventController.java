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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dto.dtoRequest.EventRequest;
import dto.dtoResponse.EventResponse;
import exceptions.BusinessException;
import jakarta.validation.Valid;
import security.CurrentUser;
import service.IAnnouncementService;
import service.IEventService;

@Controller
public class EventController {

	private final IEventService eventService;
	private final IAnnouncementService announcementService;
	private final CurrentUser currentUser;

	@Autowired
	public EventController(IEventService eventService, IAnnouncementService announcementService,
			CurrentUser currentUser) {
		this.eventService = eventService;
		this.announcementService = announcementService;
		this.currentUser = currentUser;
	}

	// ---------- member pages ----------

	// GET /events - upcoming events, or a title search with ?title=
	@GetMapping("/events")
	public String listEvents(@RequestParam(value = "title", required = false) String title, Model model) {
		List<EventResponse> events;

		if (title == null || title.isBlank()) {
			events = eventService.getUpcomingEvents();
		} else {
			events = eventService.searchByTitle(title);
		}

		model.addAttribute("events", events);
		model.addAttribute("search", title);
		return "events/list";
	}

	// GET /events/all - every event, past ones too
	@GetMapping("/events/all")
	public String listAllEvents(Model model) {
		model.addAttribute("events", eventService.getAllEvents());
		return "events/list";
	}

	// GET /events/{id} - one event with its announcements and the register button
	@GetMapping("/events/{id}")
	public String showEvent(@PathVariable("id") long id, Model model) {
		model.addAttribute("event", eventService.getEventById(id));
		model.addAttribute("announcements", announcementService.getAnnouncementsByEvent(id));
		return "events/detail";
	}

	// ---------- admin pages (secured by /admin/** in SecurityConfig) ----------

	// GET /admin/events/new
	@GetMapping("/admin/events/new")
	public String showCreateForm(Model model) {
		model.addAttribute("eventRequest", new EventRequest());
		prepareForm(model, "Créer un événement", "/admin/events");
		return "events/form";
	}

	// POST /admin/events
	@PostMapping("/admin/events")
	public String createEvent(@Valid @ModelAttribute("eventRequest") EventRequest request,
			BindingResult result, Model model) {

		if (result.hasErrors()) {
			prepareForm(model, "Créer un événement", "/admin/events");
			return "events/form";
		}

		// the organizer is the logged-in member, so he needs a profile
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}

		eventService.createEvent(request, currentUser.getProfileId());
		return "redirect:/events";
	}

	// GET /admin/events/{id}/edit
	@GetMapping("/admin/events/{id}/edit")
	public String showEditForm(@PathVariable("id") long id, Model model) {
		model.addAttribute("eventRequest", eventService.getEventRequest(id));
		prepareForm(model, "Modifier l'événement", "/admin/events/" + id + "/update");
		return "events/form";
	}

	// POST /admin/events/{id}/update
	@PostMapping("/admin/events/{id}/update")
	public String updateEvent(@PathVariable("id") long id,
			@Valid @ModelAttribute("eventRequest") EventRequest request,
			BindingResult result, Model model) {

		String formAction = "/admin/events/" + id + "/update";

		if (result.hasErrors()) {
			prepareForm(model, "Modifier l'événement", formAction);
			return "events/form";
		}

		try {
			eventService.updateEvent(id, request);
		} catch (BusinessException e) {
			// e.g. capacity lower than the number of approved registrations
			result.reject("event.error", e.getMessage());
			prepareForm(model, "Modifier l'événement", formAction);
			return "events/form";
		}

		return "redirect:/events/" + id;
	}

	// POST /admin/events/{id}/delete
	@PostMapping("/admin/events/{id}/delete")
	public String deleteEvent(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
		try {
			eventService.deleteEvent(id);
			redirectAttributes.addFlashAttribute("message", "Événement supprimé");
		} catch (BusinessException e) {
			// the event still has registrations
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/events";
	}

	// ---------- helper ----------

	private void prepareForm(Model model, String pageTitle, String formAction) {
		model.addAttribute("pageTitle", pageTitle);
		model.addAttribute("formAction", formAction);
	}
}
