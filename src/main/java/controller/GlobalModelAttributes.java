package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import security.CurrentUser;

// Adds "isAdmin" to the model of every page, so the templates can show or hide admin links.
@ControllerAdvice
public class GlobalModelAttributes {

	private final CurrentUser currentUser;

	@Autowired
	public GlobalModelAttributes(CurrentUser currentUser) {
		this.currentUser = currentUser;
	}

	@ModelAttribute("isAdmin")
	public boolean isAdmin() {
		return currentUser.isAdmin();
	}
}
