package tn.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.stages.model.Enseignant;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.GestionException;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {

	private final EnseignantService enseignantService;

	public EnseignantController(EnseignantService enseignantService) {
		this.enseignantService = enseignantService;
	}

	// le compte est géré par le service, jamais rempli directement par le formulaire
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.setDisallowedFields("utilisateur", "utilisateur.*");
	}

	@GetMapping
	public String liste(Model model) {
		model.addAttribute("enseignants", enseignantService.lister());
		return "enseignants";
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("enseignant", new Enseignant());
		return "formEnseignant";
	}

	@GetMapping("/{id}")
	public String modifier(Model model, @PathVariable Long id) {
		Enseignant enseignant = enseignantService.trouver(id);
		model.addAttribute("enseignant", enseignant);
		model.addAttribute("username", enseignant.getUtilisateur().getUsername());
		return "formEnseignant";
	}

	@PostMapping
	public String enregistrer(Model model, @Valid Enseignant enseignant, BindingResult erreurs,
			@RequestParam String username, @RequestParam String password,
			RedirectAttributes redirection) {
		model.addAttribute("username", username);
		if (erreurs.hasErrors())
			return "formEnseignant";
		try {
			enseignantService.enregistrer(enseignant, username, password);
		} catch (GestionException e) {
			model.addAttribute("erreur", e.getMessage());
			return "formEnseignant";
		}
		redirection.addFlashAttribute("message", "Enseignant enregistré");
		return "redirect:/admin/enseignants";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		try {
			enseignantService.supprimer(id);
			redirection.addFlashAttribute("message", "Enseignant supprimé");
		} catch (GestionException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/enseignants";
	}
}
