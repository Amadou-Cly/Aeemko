package service;

import java.util.List;
 
import dto.dtoRequest.AnnouncementRequest;
import dto.dtoResponse.AnnouncementResponse;
 
public interface IAnnouncementService {
 
	// profileId = the author (the logged-in member)
	AnnouncementResponse createAnnouncement(AnnouncementRequest request, long profileId);
 
	AnnouncementResponse getAnnouncementById(long announcementId);
 
	// pre-fills the edit form
	AnnouncementRequest getAnnouncementRequest(long announcementId);
 
	// most recent first
	List<AnnouncementResponse> getAllAnnouncements();
 
	// announcements not linked to any event
	List<AnnouncementResponse> getGeneralAnnouncements();
 
	List<AnnouncementResponse> getAnnouncementsByEvent(long eventId);
 
	AnnouncementResponse updateAnnouncement(long announcementId, AnnouncementRequest request);
 
	void deleteAnnouncement(long announcementId);
}
 
