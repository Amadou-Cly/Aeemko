package serviceImpl; 
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dto.dtoRequest.AnnouncementRequest;
import dto.dtoResponse.AnnouncementResponse;
import exceptions.ResourceNotFoundException;
import mapper.DtoMapper;
import model.Announcement;
import model.Event;
import model.Profile;
import repository.IAnnouncementRepo;
import repository.IEventRepo;
import repository.IProfileRepo;
import service.IAnnouncementService;

 
@Service
@Transactional
public class AnnouncementServiceImpl implements IAnnouncementService {
 
	private final IAnnouncementRepo announcementRepository;
	private final IEventRepo eventRepository;
	private final IProfileRepo profileRepository;
	private final DtoMapper mapper;
 
	@Autowired
	public AnnouncementServiceImpl(IAnnouncementRepo announcementRepository,
			IEventRepo eventRepository, IProfileRepo profileRepository, DtoMapper mapper) {
		this.announcementRepository = announcementRepository;
		this.eventRepository = eventRepository;
		this.profileRepository = profileRepository;
		this.mapper = mapper;
	}
 
	@Override
	public AnnouncementResponse createAnnouncement(AnnouncementRequest request, long profileId) {
		Profile author = findProfile(profileId);
		Event event = resolveEvent(request.getEventId());
 
		Announcement announcement = new Announcement(request.getTitle(), request.getContent(), author, event);
 
		Announcement savedAnnouncement = announcementRepository.save(announcement);
		return mapper.toAnnouncementResponse(savedAnnouncement);
	}
 
	@Override
	@Transactional(readOnly = true)
	public AnnouncementResponse getAnnouncementById(long announcementId) {
		Announcement announcement = findAnnouncement(announcementId);
		return mapper.toAnnouncementResponse(announcement);
	}
 
	@Override
	@Transactional(readOnly = true)
	public AnnouncementRequest getAnnouncementRequest(long announcementId) {
		Announcement announcement = findAnnouncement(announcementId);
		return mapper.toAnnouncementRequest(announcement);
	}
 
	@Override
	@Transactional(readOnly = true)
	public List<AnnouncementResponse> getAllAnnouncements() {
		List<AnnouncementResponse> responses = new ArrayList<>();
 
		// most recent first
		for (Announcement announcement : announcementRepository.findAllByOrderByPostedDateDesc()) {
			responses.add(mapper.toAnnouncementResponse(announcement));
		}
 
		return responses;
	}
 
	@Override
	@Transactional(readOnly = true)
	public List<AnnouncementResponse> getGeneralAnnouncements() {
		List<AnnouncementResponse> responses = new ArrayList<>();
 
		for (Announcement announcement : announcementRepository.findByEventIsNullOrderByPostedDateDesc()) {
			responses.add(mapper.toAnnouncementResponse(announcement));
		}
 
		return responses;
	}
 
	@Override
	@Transactional(readOnly = true)
	public List<AnnouncementResponse> getAnnouncementsByEvent(long eventId) {
		Event event = findEvent(eventId);
		List<AnnouncementResponse> responses = new ArrayList<>();
 
		for (Announcement announcement : announcementRepository.findByEvent(event)) {
			responses.add(mapper.toAnnouncementResponse(announcement));
		}
 
		return responses;
	}
 
	@Override
	public AnnouncementResponse updateAnnouncement(long announcementId, AnnouncementRequest request) {
		Announcement announcement = findAnnouncement(announcementId);
 
		announcement.setTitle(request.getTitle());
		announcement.setContent(request.getContent());
		announcement.setEvent(resolveEvent(request.getEventId()));
		// the author and the posted date do not change on edit
 
		Announcement savedAnnouncement = announcementRepository.save(announcement);
		return mapper.toAnnouncementResponse(savedAnnouncement);
	}
 
	@Override
	public void deleteAnnouncement(long announcementId) {
		Announcement announcement = findAnnouncement(announcementId);
		announcementRepository.delete(announcement);
	}
 
	// ---------- helpers ----------
 
	private Announcement findAnnouncement(long announcementId) {
		Optional<Announcement> optionalAnnouncement = announcementRepository.findById(announcementId);
 
		if (optionalAnnouncement.isEmpty()) {
			throw new ResourceNotFoundException("Annonce", announcementId);
		}
 
		return optionalAnnouncement.get();
	}
 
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
 
	// the event is optional: no id means a general announcement
	private Event resolveEvent(Long eventId) {
		if (eventId == null) {
			return null;
		}
		return findEvent(eventId);
	}
}
 