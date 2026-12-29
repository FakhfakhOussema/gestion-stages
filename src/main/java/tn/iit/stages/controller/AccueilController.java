package tn.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import tn.iit.stages.service.StageService;

@Controller
public class AccueilController {

	private final StageService stageService;

	public AccueilController(StageService stageService) {
		this.stageService = stageService;
	}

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

	// tableau de bord : les mêmes chiffres que la page des statistiques
	@GetMapping("/admin")
	public String admin(Model model) {
		model.addAllAttributes(stageService.statistiques());
		return "index";
	}
}
