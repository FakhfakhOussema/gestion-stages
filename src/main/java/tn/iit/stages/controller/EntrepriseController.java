package tn.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.GestionException;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseController {

	private final EntrepriseService entrepriseService;

	public EntrepriseController(EntrepriseService entrepriseService) {
		this.entrepriseService = entrepriseService;
	}

	@GetMapping
	public String liste(Model model) {
		model.addAttribute("entreprises", entrepriseService.lister());
		return "entreprises";
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("entreprise", new Entreprise());
		return "formEntreprise";
	}

	@GetMapping("/{id}")
	public String modifier(Model model, @PathVariable Long id) {
		model.addAttribute("entreprise", entrepriseService.trouver(id));
		return "formEntreprise";
	}

	@PostMapping
	public String enregistrer(@Valid Entreprise entreprise, BindingResult erreurs,
			RedirectAttributes redirection) {
		if (erreurs.hasErrors())
			return "formEntreprise";
		entrepriseService.enregistrer(entreprise);
		redirection.addFlashAttribute("message", "Entreprise enregistrée");
		return "redirect:/admin/entreprises";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		try {
			entrepriseService.supprimer(id);
			redirection.addFlashAttribute("message", "Entreprise supprimée");
		} catch (GestionException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/entreprises";
	}
}
