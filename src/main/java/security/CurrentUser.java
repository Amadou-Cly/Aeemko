package security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import exceptions.BusinessException;
import exceptions.ResourceNotFoundException;
import model.Profile;
import model.User;
import repository.IProfileRepo;
import repository.IUserRepo;

// Answers "who is logged in?" for the controllers.
@Component
public class CurrentUser {

	private final IUserRepo userRepository;
	private final IProfileRepo profileRepository;

	@Autowired
	public CurrentUser(IUserRepo userRepository, IProfileRepo profileRepository) {
		this.userRepository = userRepository;
		this.profileRepository = profileRepository;
	}

	public String getUserName() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication.getName();
	}

	// Admin and Manager can use the /admin pages
	public boolean isAdmin() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null) {
			return false;
		}

		for (GrantedAuthority authority : authentication.getAuthorities()) {
			String role = authority.getAuthority();
			if (role.equals("ROLE_Admin") || role.equals("ROLE_Manager")) {
				return true;
			}
		}
		return false;
	}

	public long getUserId() {
		return findUser().getId();
	}

	public boolean hasProfile() {
		return profileRepository.existsByUser(findUser());
	}

	public long getProfileId() {
		Optional<Profile> optionalProfile = profileRepository.findByUser(findUser());

		if (optionalProfile.isEmpty()) {
			throw new BusinessException("Veuillez d'abord créer votre profil");
		}

		return optionalProfile.get().getProfileId();
	}

	private User findUser() {
		Optional<User> optionalUser = userRepository.findByUserName(getUserName());

		if (optionalUser.isEmpty()) {
			throw new ResourceNotFoundException("Utilisateur introuvable : " + getUserName());
		}

		return optionalUser.get();
	}
}
