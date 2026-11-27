package serviceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dto.dtoRequest.EventRegistrationRequest;
import dto.dtoResponse.EventRegistrationResponse;
import exceptions.AlreadyRegisteredException;
import exceptions.BusinessException;
import exceptions.EventFullException;
import exceptions.ResourceNotFoundException;
import mapper.DtoMapper;
import model.Event;
import model.EventRegistration;
import model.Profile;
import model.RegistStatus;
import repository.IEventRegistrationRepo;
import repository.IEventRepo;
import repository.IProfileRepo;
import service.IEventRegistrationService;
 
@Service
@Transactional
public class EventRegistrationServiceImpl implements IEventRegistrationService {
 
	private final IEventRegistrationRepo registrationRepository;
	private final IEventRepo eventRepository;
	private final IProfileRepo profileRepository;
	private final DtoMapper mapper;
 
	@Autowired
	public EventRegistrationServiceImpl(IEventRegistrationRepo registrationRepository,
			IEventRepo eventRepository, IProfileRepo profileRepository, DtoMapper mapper) {
		this.registrationRepository = registrationRepository;
		this.eventRepository = eventRepository;
		this.profileRepository = profileRepository;
		this.mapper = mapper;
	}
 
	@Override
	public EventRegistrationResponse register(long profileId, EventRegistrationRequest request) {
		Profile profile = findProfile(profileId);
		Event event = findEvent(request.getEventId());
 
		// 1. already registered? (a cancelled registration does not count)
		Optional<EventRegistration> existing = registrationRepository.findByProfileAndEvent(profile, event);
		if (existing.isPresent() && existing.get().getStatus() != RegistStatus.Cancelled) {
			throw new AlreadyRegisteredException();
		}
 
		// 2. event already over?
		if (event.getEventDate().isBefore(LocalDate.now())) {
			throw new BusinessException("Les inscriptions sont fermées : cet événement est déjà passé");
		}
 
		// 3. still some room?
		assertHasSeat(event);
 
		// 4. re-open a cancelled registration, or create a new one.
		// (the unique constraint profile_id + event_id forbids a second row for the same pair)
		EventRegistration registration;
		if (existing.isPresent()) {
			registration = existing.get();
			registration.setStatus(RegistStatus.Pending);
		} else {
			registration = new EventRegistration(profile, event,  LocalDateTime.now(), RegistStatus.Pending);
		}
 
		EventRegistration savedRegistration = registrationRepository.save(registration);
		return mapper.toRegistrationResponse(savedRegistration);
	}
 
	@Override
	public EventRegistrationResponse approve(long registrationId) {
		EventRegistration registration = findRegistration(registrationId);
 
		if (registration.getStatus() == RegistStatus.Approved) {
			throw new BusinessException("Cette inscription est déjà approuvée");
		}
		if (registration.getStatus() == RegistStatus.Cancelled) {
			throw new BusinessException("Cette inscription a été annulée");
		}
 
		// capacity is checked again here: many pending requests can exist for the last seats
		assertHasSeat(registration.getEvent());
 
		registration.setStatus(RegistStatus.Approved);
 
		EventRegistration savedRegistration = registrationRepository.save(registration);
		return mapper.toRegistrationResponse(savedRegistration);
	}
 
	@Override
	public EventRegistrationResponse cancel(long registrationId, long profileId) {
		EventRegistration registration = findRegistration(registrationId);
 
		if (registration.getProfile().getProfileId() != profileId) {
			throw new BusinessException("Vous ne pouvez annuler que vos propres inscriptions");
		}
		if (registration.getStatus() == RegistStatus.Cancelled) {
			throw new BusinessException("Cette inscription est déjà annulée");
		}
 
		registration.setStatus(RegistStatus.Cancelled);
 
		EventRegistration savedRegistration = registrationRepository.save(registration);
		return mapper.toRegistrationResponse(savedRegistration);
	}
 
	@Override
	@Transactional(readOnly = true)
	public EventRegistrationResponse getRegistrationById(long registrationId) {
		EventRegistration registration = findRegistration(registrationId);
		return mapper.toRegistrationResponse(registration);
	}
 
	@Override
	@Transactional(readOnly = true)
	public List<EventRegistrationResponse> getRegistrationsByProfile(long profileId) {
		Profile profile = findProfile(profileId);
		List<EventRegistrationResponse> responses = new ArrayList<>();
 
		for (EventRegistration registration : registrationRepository.findByProfile(profile)) {
			responses.add(mapper.toRegistrationResponse(registration));
		}
 
		return responses;
	}
 
	@Override
	@Transactional(readOnly = true)
	public List<EventRegistrationResponse> getRegistrationsByEvent(long eventId) {
		Event event = findEvent(eventId);
		List<EventRegistrationResponse> responses = new ArrayList<>();
 
		for (EventRegistration registration : registrationRepository.findByEvent(event)) {
			responses.add(mapper.toRegistrationResponse(registration));
		}
 
		return responses;
	}
 
	@Override
	@Transactional(readOnly = true)
	public List<EventRegistrationResponse> getPendingRegistrations() {
		List<EventRegistrationResponse> responses = new ArrayList<>();
 
		for (EventRegistration registration : registrationRepository.findByStatus(RegistStatus.Pending)) {
			responses.add(mapper.toRegistrationResponse(registration));
		}
 
		return responses;
	}
 
	// ---------- helpers ----------
 
	private void assertHasSeat(Event event) {
		long approved = registrationRepository.countByEventAndStatus(event, RegistStatus.Approved);
		if (approved >= event.getCapacity()) {
			throw new EventFullException(event.getTitle());
		}
	}
 
	private Profile findProfile(long profileId) {
		Optional<Profile> optionalProfile = profileRepository.findById(profileId);
 
		if (optionalProfile.isEmpty()) {
			throw new ResourceNotFoundException("Profil", profileId);
		}
 
		return optionalProfile.get();
	}
 
	private Event findEvent(long eventId) {
		Optional<Event> optionalEvent = eventRepository.findById(eventId);
 
		if (optionalEvent.isEmpty()) {
			throw new ResourceNotFoundException("Événement", eventId);
		}
 
		return optionalEvent.get();
	}
 
	private EventRegistration findRegistration(long registrationId) {
		Optional<EventRegistration> optionalRegistration = registrationRepository.findById(registrationId);
 
		if (optionalRegistration.isEmpty()) {
			throw new ResourceNotFoundException("Inscription", registrationId);
		}
 
		return optionalRegistration.get();
	}
}
 