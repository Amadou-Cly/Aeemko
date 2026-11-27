package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import dto.dtoRequest.UserRegistrationRequest;
import exceptions.BusinessException;
import jakarta.validation.Valid;
import service.IUserService;

@Controller
public class AuthController {

	private final IUserService userService;

	@Autowired
	public AuthController(IUserService userService) {
		this.userService = userService;
	}

	// GET /login - the login itself (POST /login) is handled by Spring Security
	@GetMapping("/login")
	public String showLoginPage() {
		return "authentication/login";
	}

	// GET /register - show the empty registration form
	@GetMapping("/register")
	public String showRegisterForm(Model model) {
		model.addAttribute("userRegistrationRequest", new UserRegistrationRequest());
		return "authentication/register";
	}

	// POST /register - validate, then let the service check duplicates and hash the password
	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("userRegistrationRequest") UserRegistrationRequest dto,
			BindingResult result) {

		if (result.hasErrors()) {
			return "authentication/register";
		}

		try {
			userService.register(dto);
		} catch (BusinessException e) {
			// duplicate email/username or passwords not matching: stay on the form
			result.reject("registration.error", e.getMessage());
			return "authentication/register";
		}

		return "redirect:/login?registered";
	}
}
