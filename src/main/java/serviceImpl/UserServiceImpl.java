package serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dto.dtoRequest.UserRegistrationRequest;
import dto.dtoResponse.UserResponse;
import exceptions.BusinessException;
import exceptions.DuplicateResourceException;
import exceptions.PassWordMismatchException;
import exceptions.ResourceNotFoundException;
import mapper.DtoMapper;
import model.User;
import model.UserRole;
import repository.IProfileRepo;
import repository.IUserRepo;
import service.IUserService;

@Service
@Transactional
public class UserServiceImpl implements IUserService {
	 
	private final IUserRepo userRepository;
	private final IProfileRepo profileRepository;
	private final PasswordEncoder passwordEncoder;
	private final DtoMapper mapper;
 
	@Autowired
	public UserServiceImpl(IUserRepo userRepository, IProfileRepo profileRepository,
			PasswordEncoder passwordEncoder, DtoMapper mapper) {
		this.userRepository = userRepository;
		this.profileRepository = profileRepository;
		this.passwordEncoder = passwordEncoder;
		this.mapper = mapper;
		}

	@Override
	public UserResponse register(UserRegistrationRequest dto) {
		if (!dto.getPassword().equals(dto.getConfirmPassword())) {
			throw new PassWordMismatchException();
			}
		String email = dto.getEmail().trim().toLowerCase();
		 
		if (userRepository.existsByUserName(dto.getUserName())) {
			throw new DuplicateResourceException("Ce nom d'utilisateur est déjà utilisé");
		}
		if (userRepository.existsByEmail(email)) {
			throw new DuplicateResourceException("Cet email est déjà utilisé");
		}
 
		// the raw password is hashed here: the entity only ever holds the hash
		User user = new User(dto.getUserName(), email,
				passwordEncoder.encode(dto.getPassword()), UserRole.Member);
 
		return mapper.toUserResponse(userRepository.save(user));
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse getUserById(long userId) {
			return mapper.toUserResponse(findUser(userId));
		}

	@Override
	public List<UserResponse> getAllUsers() {
		List<UserResponse> responses = new ArrayList<>();
		for (User user : userRepository.findAll()) {
			responses.add(mapper.toUserResponse(user));
		}
		return responses;
	}

	@Override
	public UserResponse changeRole(long userId, UserRole role) {
		User user = (User) findUser(userId);
		user.setUserRole(role);
		return mapper.toUserResponse(userRepository.save(user));
	}

	@Override
	public void deleteUser(long userId) {
			User user = findUser(userId);
			if (profileRepository.existsByUser(user)) {
				throw new BusinessException("Impossible de supprimer un utilisateur qui a un profil");
			}
			userRepository.delete(user);
		}
	//Helper
	private User findUser(long userId) {
		Optional<User> optionalUser = userRepository.findById(userId);

		if (optionalUser.isEmpty()) {
			throw new ResourceNotFoundException("Utilisateur", userId);
		}

		return optionalUser.get();
	}
}
