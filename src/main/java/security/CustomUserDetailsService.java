package security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import model.User;
import repository.IUserRepo;

// Tells Spring Security how to find a user at login: by user name, in our database.
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final IUserRepo userRepository;

	@Autowired
	public CustomUserDetailsService(IUserRepo userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
		Optional<User> optionalUser = userRepository.findByUserName(userName);

		if (optionalUser.isEmpty()) {
			throw new UsernameNotFoundException("Utilisateur introuvable : " + userName);
		}

		User user = optionalUser.get();

		// our own User class has the same name as Spring's, so Spring's one is written in full.
		// roles("Admin") becomes the authority ROLE_Admin; the password is the BCrypt hash.
		return org.springframework.security.core.userdetails.User
				.withUsername(user.getUserName())
				.password(user.getPassWord())
				.roles(user.getUserRole().name())
				.build();
	}
}
