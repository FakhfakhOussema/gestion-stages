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
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.GestionException;
import tn.iit.stages.service.StageService;

@Controller
@RequestMapping("/admin")
public class StageController {

	private final StageService stageService;
	private final EtudiantService etudiantService;
	private final EnseignantService enseignantService;
	private final EntrepriseService entrepriseService;

	public StageController(StageService stageService, EtudiantService etudiantService,
			EnseignantService enseignantService, EntrepriseService entrepriseService) {
		this.stageService = stageService;
		this.etudiantService = etudiantService;
		this.enseignantService = enseignantService;
		this.entrepriseService = entrepriseService;
	}

	// interdire au formulaire de modifier les champs de l'étudiant
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.setDisallowedFields("*.*");
	}

	@GetMapping("/stages")
	public String liste(Model model) {
		model.addAttribute("stages", stageService.lister());
		model.addAttribute("enseignants", enseignantService.lister());
		return "stages";
	}

	@GetMapping("/stages/nouveau")
	public String nouveau(Model model) {
		model.addAttribute("stage", new Stage());
		return formulaire(model);
	}

	@GetMapping("/stages/{id}")
	public String modifier(Model model, @PathVariable Long id) {
		model.addAttribute("stage", stageService.trouver(id));
		return formulaire(model);
	}

	@PostMapping("/stages")
	public String enregistrer(Model model, @Valid Stage stage, BindingResult erreurs, RedirectAttributes redirection) {
		if (erreurs.hasErrors())
			return formulaire(model);
		try {
			stageService.enregistrer(stage);
		} catch (GestionException e) {
			model.addAttribute("erreur", e.getMessage());
			return formulaire(model);
		}
		redirection.addFlashAttribute("message", "Stage enregistré");
		return "redirect:/admin/stages";
	}

	@PostMapping("/stages/{id}/encadrant")
	public String affecter(@PathVariable Long id, @RequestParam(required = false) Long enseignantId,
			RedirectAttributes redirection) {
		stageService.affecter(id, enseignantId);
		redirection.addFlashAttribute("message", "Encadrant mis à jour");
		return "redirect:/admin/stages";
	}

	@PostMapping("/stages/{id}/supprimer")
	public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		stageService.supprimer(id);
		redirection.addFlashAttribute("message", "Stage supprimé");
		return "redirect:/admin/stages";
	}

	@GetMapping("/statistiques")
	public String statistiques(Model model) {
		model.addAllAttributes(stageService.statistiques());
		return "statistiques";
	}

	// placer dans le modèle les listes déroulantes du formulaire
	private String formulaire(Model model) {
		model.addAttribute("etudiants", etudiantService.chercher(""));
		model.addAttribute("enseignants", enseignantService.lister());
		model.addAttribute("entreprises", entrepriseService.lister());
		model.addAttribute("statuts", StatutStage.values());
		return "formStage";
	}
}
