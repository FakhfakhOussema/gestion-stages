package tn.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class AccueilController {

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	// chaque rôle est envoyé vers son espace
	@GetMapping("/")
	public String accueil(HttpServletRequest request) {
		if (request.isUserInRole("ADMIN"))
			return "redirect:/admin";
		if (request.isUserInRole("ENSEIGNANT"))
			return "redirect:/enseignant/index.html";
		return "redirect:/etudiant/index.html";
	}

	@GetMapping("/admin")
	public String admin() {
		return "index";
	}
}
