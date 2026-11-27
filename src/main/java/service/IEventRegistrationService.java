package service;

import java.util.List;
 
import dto.dtoRequest.EventRegistrationRequest;
import dto.dtoResponse.EventRegistrationResponse;
 
public interface IEventRegistrationService {
 
	// a member asks to join an event (status Pending)
	EventRegistrationResponse register(long profileId, EventRegistrationRequest request);
 
	// admin/organizer approves a pending registration (checks capacity)
	EventRegistrationResponse approve(long registrationId);
 
	// a member cancels his own registration
	EventRegistrationResponse cancel(long registrationId, long profileId);
 
	EventRegistrationResponse getRegistrationById(long registrationId);
 
	// "my registrations" page
	List<EventRegistrationResponse> getRegistrationsByProfile(long profileId);
 
	// attendee list of an event
	List<EventRegistrationResponse> getRegistrationsByEvent(long eventId);
 
	// admin view
	List<EventRegistrationResponse> getPendingRegistrations();
}
 