package tn.iit.stages.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import tn.iit.stages.service.StageService;

@Controller
public class AccueilController {

	private final StageService stageService;
	private final String frontUrl;

	public AccueilController(StageService stageService, @Value("${app.front-url:http://localhost:3000}") String frontUrl) {
		this.stageService = stageService;
		this.frontUrl = frontUrl;
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	// chaque rôle est envoyé vers son espace ; les deux dernières pages sont sur le serveur front
	@GetMapping("/")
	public String accueil(HttpServletRequest request, Model model) {
		if (request.isUserInRole("ADMIN"))
			return "redirect:/admin";
		// Apache ajoute cet en-tête : sans lui, le navigateur parle directement au back
		if (request.getHeader("X-Forwarded-Host") == null) {
			model.addAttribute("frontUrl", frontUrl);
			return "espaceFront";
		}
		if (request.isUserInRole("ENSEIGNANT"))
			return "redirect:/enseignant/index.html";
		return "redirect:/etudiant/index.html";
	}

	// tableau de bord : les mêmes chiffres que la page des statistiques
	@GetMapping("/admin")
	public String admin(Model model) {
		model.addAllAttributes(stageService.statistiques());
		return "index";
	}
}
