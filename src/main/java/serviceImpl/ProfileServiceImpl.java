package serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dto.dtoRequest.ProfileRequest;
import dto.dtoResponse.ProfileResponse;
import exceptions.DuplicateResourceException;
import exceptions.ResourceNotFoundException;
import mapper.DtoMapper;
import model.Position;
import model.Profile;
import model.Status;
import model.User;
import repository.IProfileRepo;
import repository.IUserRepo;
import service.IProfileService;

@Service
@Transactional
public class ProfileServiceImpl implements IProfileService {

	private final IProfileRepo profileRepository;
	private final IUserRepo userRepository;
	private final DtoMapper mapper;

	@Autowired
	public ProfileServiceImpl(IProfileRepo profileRepository, IUserRepo userRepository,
			DtoMapper mapper) {
		this.profileRepository = profileRepository;
		this.userRepository = userRepository;
		this.mapper = mapper;
	}

	@Override
	public ProfileResponse createProfile(long userId, ProfileRequest request) {
		User user = findUser(userId);

		if (profileRepository.existsByUser(user)) {
			throw new DuplicateResourceException("Cet utilisateur a déjà un profil");
		}

		// position, status and isActive are NOT taken from the form:
		// a new member starts as a pending, inactive General_member
		Profile profile = new Profile(request.getFirstName(), request.getLastName(), request.getBirthDate(),
				request.getPhoneNum(), request.getEmergencyNum(), request.getActivity(),
				Position.General_member, mapper.toAddress(request.getAddress()), request.getCity(),
				request.getCountry(), Status.Pending, user, false);

		Profile savedProfile = profileRepository.save(profile);
		return mapper.toProfileResponse(savedProfile);
	}

	@Override
	@Transactional(readOnly = true)
	public ProfileResponse getProfileById(long profileId) {
		Profile profile = findProfile(profileId);
		return mapper.toProfileResponse(profile);
	}

	@Override
	@Transactional(readOnly = true)
	public ProfileResponse getProfileByUserId(long userId) {
		User user = findUser(userId);

		Optional<Profile> optionalProfile = profileRepository.findByUser(user);
		if (optionalProfile.isEmpty()) {
			throw new ResourceNotFoundException("Profil de l'utilisateur", userId);
		}

		return mapper.toProfileResponse(optionalProfile.get());
	}

	@Override
	@Transactional(readOnly = true)
	public ProfileRequest getProfileRequest(long profileId) {
		Profile profile = findProfile(profileId);
		return mapper.toProfileRequest(profile);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProfileResponse> getAllProfiles() {
		List<ProfileResponse> responses = new ArrayList<>();

		for (Profile profile : profileRepository.findAll()) {
			responses.add(mapper.toProfileResponse(profile));
		}

		return responses;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProfileResponse> searchByName(String name) {
		List<ProfileResponse> responses = new ArrayList<>();

		List<Profile> found = profileRepository
				.findByFirstNameContainingIgnoreCaseOrLastNameIgnoreCase(name, name);

		for (Profile profile : found) {
			responses.add(mapper.toProfileResponse(profile));
		}

		return responses;
	}

	@Override
	public ProfileResponse updateProfile(long profileId, ProfileRequest request) {
		Profile profile = findProfile(profileId);

		profile.setFirstName(request.getFirstName());
		profile.setLastName(request.getLastName());
		profile.setBirthDate(request.getBirthDate());
		profile.setPhoneNum(request.getPhoneNum());
		profile.setEmergenceNum(request.getEmergencyNum());
		profile.setActivity(request.getActivity());
		profile.setAddress(mapper.toAddress(request.getAddress()));
		profile.setCity(request.getCity());
		profile.setCountry(request.getCountry());
		// position and status are not touched here: only an admin changes them

		Profile savedProfile = profileRepository.save(profile);
		return mapper.toProfileResponse(savedProfile);
	}

	@Override
	public ProfileResponse changePosition(long profileId, Position position) {
		Profile profile = findProfile(profileId);
		profile.setPosition(position);

		Profile savedProfile = profileRepository.save(profile);
		return mapper.toProfileResponse(savedProfile);
	}

	@Override
	public ProfileResponse changeStatus(long profileId, Status status) {
		Profile profile = findProfile(profileId);
		profile.setStatus(status);

		// keep isActive in sync with the status
		if (status == Status.Active) {
			profile.setActive(true);
		} else {
			profile.setActive(false);
		}

		Profile savedProfile = profileRepository.save(profile);
		return mapper.toProfileResponse(savedProfile);
	}

	// ---------- helpers ----------

	private Profile findProfile(long profileId) {
		Optional<Profile> optionalProfile = profileRepository.findById(profileId);

		if (optionalProfile.isEmpty()) {
			throw new ResourceNotFoundException("Profil", profileId);
		}

		return optionalProfile.get();
	}

	private User findUser(long userId) {
		Optional<User> optionalUser = userRepository.findById(userId);

		if (optionalUser.isEmpty()) {
			throw new ResourceNotFoundException("Utilisateur", userId);
		}

		return optionalUser.get();
	}
}