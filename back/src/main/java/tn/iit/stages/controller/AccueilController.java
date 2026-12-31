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

	// rediriger l'utilisateur vers la page de son rôle
	@GetMapping("/")
	public String accueil(HttpServletRequest request, Model model) {
		if (request.isUserInRole("ADMIN"))
			return "redirect:/admin";
		// en-tête absent : la demande ne passe pas par le serveur front
		if (request.getHeader("X-Forwarded-Host") == null) {
			model.addAttribute("frontUrl", frontUrl);
			return "espaceFront";
		}
		if (request.isUserInRole("ENSEIGNANT"))
			return "redirect:/enseignant/index.html";
		return "redirect:/etudiant/index.html";
	}

	// afficher le tableau de bord avec les statistiques
	@GetMapping("/admin")
	public String admin(Model model) {
		model.addAllAttributes(stageService.statistiques());
		return "index";
	}
}
