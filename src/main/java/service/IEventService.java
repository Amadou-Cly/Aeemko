package service;
 
import java.util.List;
 
import dto.dtoRequest.EventRequest;
import dto.dtoResponse.EventResponse;
 
public interface IEventService {
 
	// profileId = the organizer (the logged-in member)
	EventResponse createEvent(EventRequest request, long profileId);
 
	EventResponse getEventById(long eventId);
 
	// pre-fills the edit form
	EventRequest getEventRequest(long eventId);
 
	List<EventResponse> getAllEvents();
 
	List<EventResponse> getUpcomingEvents();
 
	List<EventResponse> searchByTitle(String title);
 
	EventResponse updateEvent(long eventId, EventRequest request);
 
	void deleteEvent(long eventId);
}
