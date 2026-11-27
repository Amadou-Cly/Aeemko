package service;

import java.util.List;

import dto.dtoRequest.ProfileRequest;
import dto.dtoResponse.ProfileResponse;
import model.Position;
import model.Status;

public interface IProfileService {
	// one profile per user; starts as Pending, General_member, not active
		ProfileResponse createProfile(long userId, ProfileRequest request);
	 
		ProfileResponse getProfileById(long profileId);
	 
		// the controller uses this to find the profile of the logged-in user
		ProfileResponse getProfileByUserId(long userId);
	 
		// pre-fills the edit form
		ProfileRequest getProfileRequest(long profileId);
	 
		List<ProfileResponse> getAllProfiles();
	 
		List<ProfileResponse> searchByName(String name);
	 
		ProfileResponse updateProfile(long profileId, ProfileRequest request);
	 
		// admin actions
		ProfileResponse changePosition(long profileId, Position position);
	 
		ProfileResponse changeStatus(long profileId, Status status);



}
