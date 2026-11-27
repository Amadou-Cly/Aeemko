package serviceImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dto.dtoRequest.EventRequest;
import dto.dtoResponse.EventResponse;
import exceptions.BusinessException;
import exceptions.ResourceNotFoundException;
import mapper.DtoMapper;
import model.Announcement;
import model.Event;
import model.Profile;
import model.RegistStatus;
import repository.IAnnouncementRepo;
import repository.IEventRegistrationRepo;
import repository.IEventRepo;
import repository.IProfileRepo;
import service.IEventService;

@Service
@Transactional
public class EventServiceImpl implements IEventService {

	private final IEventRepo eventRepository;
	private final IProfileRepo profileRepository;
	private final IEventRegistrationRepo registrationRepository;
	private final IAnnouncementRepo announcementRepository;
	private final DtoMapper mapper;

	@Autowired
	public EventServiceImpl(IEventRepo eventRepository, IProfileRepo profileRepository,
			IEventRegistrationRepo registrationRepository, IAnnouncementRepo announcementRepository,
			DtoMapper mapper) {
		this.eventRepository = eventRepository;
		this.profileRepository = profileRepository;
		this.registrationRepository = registrationRepository;
		this.announcementRepository = announcementRepository;
		this.mapper = mapper;
	}

	@Override
	public EventResponse createEvent(EventRequest request, long profileId) {
		Profile organizer = findProfile(profileId);

		Event event = new Event(request.getTitle(), request.getDescription(), request.getEventDate(),
				request.getEventTime(), request.getLocation(), request.getCapacity(), organizer);

		Event savedEvent = eventRepository.save(event);
		return mapper.toEventResponse(savedEvent);
	}

	@Override
	@Transactional(readOnly = true)
	public EventResponse getEventById(long eventId) {
		Event event = findEvent(eventId);
		return mapper.toEventResponse(event);
	}

	@Override
	@Transactional(readOnly = true)
	public EventRequest getEventRequest(long eventId) {
		Event event = findEvent(eventId);
		return mapper.toEventRequest(event);
	}

	@Override
	@Transactional(readOnly = true)
	public List<EventResponse> getAllEvents() {
		List<EventResponse> responses = new ArrayList<>();

		// latest date first
		List<Event> events = eventRepository.findAll(Sort.by("eventDate").descending());

		for (Event event : events) {
			responses.add(mapper.toEventResponse(event));
		}

		return responses;
	}

	@Override
	@Transactional(readOnly = true)
	public List<EventResponse> getUpcomingEvents() {
		List<EventResponse> responses = new ArrayList<>();

		// minusDays(1) so that events happening today are still "upcoming"
		LocalDate yesterday = LocalDate.now().minusDays(1);
		List<Event> events = eventRepository.findByEventDateAfterOrderByEventDateAsc(yesterday);

		for (Event event : events) {
			responses.add(mapper.toEventResponse(event));
		}

		return responses;
	}

	@Override
	@Transactional(readOnly = true)
	public List<EventResponse> searchByTitle(String title) {
		List<EventResponse> responses = new ArrayList<>();

		for (Event event : eventRepository.findByTitleContainingIgnoreCase(title)) {
			responses.add(mapper.toEventResponse(event));
		}

		return responses;
	}

	@Override
	public EventResponse updateEvent(long eventId, EventRequest request) {
		Event event = findEvent(eventId);

		// the capacity can't drop below the seats already approved
		long approved = registrationRepository.countByEventAndStatus(event, RegistStatus.Approved);
		if (request.getCapacity() < approved) {
			throw new BusinessException(
					"La capacité ne peut pas être inférieure au nombre d'inscriptions approuvées (" + approved + ")");
		}

		event.setTitle(request.getTitle());
		event.setDescription(request.getDescription());
		event.setEventDate(request.getEventDate());
		event.setEventTime(request.getEventTime());
		event.setLocation(request.getLocation());
		event.setCapacity(request.getCapacity());
		// the organizer does not change on edit

		Event savedEvent = eventRepository.save(event);
		return mapper.toEventResponse(savedEvent);
	}

	@Override
	public void deleteEvent(long eventId) {
		Event event = findEvent(eventId);

		// registrations are real member data: block the deletion instead of erasing them
		if (registrationRepository.existsByEvent(event)) {
			throw new BusinessException("Impossible de supprimer un événement qui a des inscriptions");
		}

		// announcements about this event stay, as general announcements
		List<Announcement> linked = announcementRepository.findByEvent(event);
		for (Announcement announcement : linked) {
			announcement.setEvent(null);
		}
		announcementRepository.saveAll(linked);

		eventRepository.delete(event);
	}

	// ---------- helpers ----------

	private Event findEvent(long eventId) {
		Optional<Event> optionalEvent = eventRepository.findById(eventId);

		if (optionalEvent.isEmpty()) {
			throw new ResourceNotFoundException("Événement", eventId);
		}

		return optionalEvent.get();
	}

	private Profile findProfile(long profileId) {
		Optional<Profile> optionalProfile = profileRepository.findById(profileId);

		if (optionalProfile.isEmpty()) {
			throw new ResourceNotFoundException("Profil", profileId);
		}

		return optionalProfile.get();
	}
}