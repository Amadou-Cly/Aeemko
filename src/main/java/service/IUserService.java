
package service;
 
import java.util.List;
 
import dto.dtoRequest.UserRegistrationRequest;
import dto.dtoResponse.UserResponse;
import model.UserRole;
 
public interface IUserService {
 
	// validates passwords, checks duplicates, hashes the password, role = Member
	UserResponse register(UserRegistrationRequest dto);
 
	UserResponse getUserById(long userId);
 
	List<UserResponse> getAllUsers();
 
	// admin action
	UserResponse changeRole(long userId, UserRole role);
 
	// only allowed when the user has no profile
	void deleteUser(long userId);
}
 