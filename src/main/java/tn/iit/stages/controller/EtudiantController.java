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
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.GestionException;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {

	private final EtudiantService etudiantService;

	public EtudiantController(EtudiantService etudiantService) {
		this.etudiantService = etudiantService;
	}

	// le compte est géré par le service, jamais rempli directement par le formulaire
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.setDisallowedFields("utilisateur", "utilisateur.*");
	}

	@GetMapping
	public String liste(Model model, @RequestParam(defaultValue = "") String motCle) {
		model.addAttribute("etudiants", etudiantService.chercher(motCle));
		model.addAttribute("motCle", motCle);
		return "etudiants";
	}

	@GetMapping("/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("etudiant", new Etudiant());
		return "formEtudiant";
	}

	@GetMapping("/{id}")
	public String modifier(Model model, @PathVariable Long id) {
		Etudiant etudiant = etudiantService.trouver(id);
		model.addAttribute("etudiant", etudiant);
		model.addAttribute("username", etudiant.getUtilisateur().getUsername());
		return "formEtudiant";
	}

	@PostMapping
	public String enregistrer(Model model, @Valid Etudiant etudiant, BindingResult erreurs,
			@RequestParam String username, @RequestParam String password,
			RedirectAttributes redirection) {
		model.addAttribute("username", username);
		if (erreurs.hasErrors())
			return "formEtudiant";
		try {
			etudiantService.enregistrer(etudiant, username, password);
		} catch (GestionException e) {
			model.addAttribute("erreur", e.getMessage());
			return "formEtudiant";
		}
		redirection.addFlashAttribute("message", "Étudiant enregistré");
		return "redirect:/admin/etudiants";
	}

	@PostMapping("/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		try {
			etudiantService.supprimer(id);
			redirection.addFlashAttribute("message", "Étudiant supprimé");
		} catch (GestionException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/etudiants";
	}
}
