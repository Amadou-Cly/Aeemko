package mapper;
 
import org.springframework.stereotype.Component;
 
import dto.dtoRequest.AddressRequest;
import dto.dtoRequest.AnnouncementRequest;
import dto.dtoRequest.EventRequest;
import dto.dtoRequest.ProfileRequest;
import dto.dtoResponse.AnnouncementResponse;
import dto.dtoResponse.EventRegistrationResponse;
import dto.dtoResponse.EventResponse;
import dto.dtoResponse.ProfileResponse;
import dto.dtoResponse.UserResponse;
import model.Address;
import model.Announcement;
import model.Event;
import model.EventRegistration;
import model.Profile;
import model.User;
 
// One place that converts entities to DTOs (and back for edit forms),
// so the services don't repeat the same mapping code.
@Component
public class DtoMapper {
 
	// "Firstname Lastname", or "-" when there is no profile
	public String fullName(Profile profile) {
		if (profile == null) {
			return "-";
		}
		return profile.getFirstName() + " " + profile.getLastName();
	}
 
	// ---------- User ----------
 
	public UserResponse toUserResponse(User user) {
		return new UserResponse(user.getId(), user.getUserName(), user.getEmail(), user.getUserRole());
	}
 
	// ---------- Profile ----------
 
	public ProfileResponse toProfileResponse(Profile profile) {
		return new ProfileResponse(profile.getProfileId(), fullName(profile), profile.getPosition(),
				profile.getActivity(), profile.getStatus(), profile.getCity(), profile.getCountry(),
				profile.isActive());
	}
 
	// used to pre-fill the edit form
	public ProfileRequest toProfileRequest(Profile profile) {
		return new ProfileRequest(profile.getFirstName(), profile.getLastName(), profile.getBirthDate(),
				profile.getPhoneNum(), profile.getEmergenceNum(), profile.getActivity(),
				toAddressRequest(profile.getAddress()), profile.getCity(), profile.getCountry());
	}
 
	public AddressRequest toAddressRequest(Address address) {
		if (address == null) {
			return new AddressRequest();
		}
		return new AddressRequest(address.getTitle(), address.getStreet(), address.getHouseNo(),
				address.getApartNo(), address.getDistrict(), address.getCodePostal());
	}
 
	public Address toAddress(AddressRequest dto) {
		return new Address(dto.getTitle(), dto.getStreet(), dto.getHouseNo(), dto.getApartNo(),
				dto.getDistrict(), dto.getCodePostal());
	}
 
	// ---------- Event ----------
 
	public EventResponse toEventResponse(Event event) {
		return new EventResponse(event.getEventId(), event.getTitle(), event.getDescription(),
				event.getEventDate(), event.getEventTime(), event.getLocation(), event.getCapacity(),
				fullName(event.getProfile()));
	}
 
	// used to pre-fill the edit form
	public EventRequest toEventRequest(Event event) {
		return new EventRequest(event.getTitle(), event.getDescription(), event.getEventDate(),
				event.getEventTime(), event.getLocation(), event.getCapacity());
	}
 
	// ---------- Announcement ----------
 
	public AnnouncementResponse toAnnouncementResponse(Announcement announcement) {
		Event event = announcement.getEvent();
 
		// a general announcement has no event, so both stay null
		Long eventId = null;
		String eventTitle = null;
 
		if (event != null) {
			eventId = event.getEventId();
			eventTitle = event.getTitle();
		}
 
		return new AnnouncementResponse(announcement.getAnnouncementId(), announcement.getTitle(),
				announcement.getContent(), announcement.getPostedDate(), fullName(announcement.getProfile()),
				eventId, eventTitle);
	}
 
	// used to pre-fill the edit form
	public AnnouncementRequest toAnnouncementRequest(Announcement announcement) {
		Event event = announcement.getEvent();
 
		Long eventId = null;
		if (event != null) {
			eventId = event.getEventId();
		}
 
		return new AnnouncementRequest(announcement.getTitle(), announcement.getContent(), eventId);
	}
 
	// ---------- EventRegistration ----------
 
	public EventRegistrationResponse toRegistrationResponse(EventRegistration registration) {
		Event event = registration.getEvent();
		return new EventRegistrationResponse(registration.getRegistrationId(), event.getEventId(),
				event.getTitle(), event.getEventDate(), fullName(registration.getProfile()),
				registration.getStatus(), registration.getRegistrationDate());
	}
}
 