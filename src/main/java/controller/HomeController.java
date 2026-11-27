package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import security.CurrentUser;

@Controller
public class HomeController {

	private final CurrentUser currentUser;

	@Autowired
	public HomeController(CurrentUser currentUser) {
		this.currentUser = currentUser;
	}

	// GET / - after login: no profile yet -> create it, otherwise go to the events
	@GetMapping("/")
	public String home() {
		if (!currentUser.hasProfile()) {
			return "redirect:/profiles/new";
		}
		return "redirect:/events";
	}
}
