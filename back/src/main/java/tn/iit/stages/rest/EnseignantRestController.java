package tn.iit.stages.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.iit.stages.dto.EtapeDto;
import tn.iit.stages.dto.ObservationDto;
import tn.iit.stages.dto.ReunionDto;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.dto.SuiviDto;
import tn.iit.stages.service.SuiviService;

// Principal contient le login de l'enseignant connecté
@RestController
@RequestMapping("/api/enseignant")
public class EnseignantRestController {

	private final SuiviService suiviService;

	public EnseignantRestController(SuiviService suiviService) {
		this.suiviService = suiviService;
	}

	@GetMapping("/stages")
	public List<StageDto> stages(Principal principal) {
		return suiviService.stagesEncadres(principal.getName());
	}

	@GetMapping("/stages/{id}")
	public SuiviDto stage(@PathVariable Long id, Principal principal) {
		return suiviService.suiviPourEncadrant(id, principal.getName());
	}

	@PostMapping("/stages/{id}/reunions")
	@ResponseStatus(HttpStatus.CREATED)
	public ReunionDto ajouterReunion(@PathVariable Long id, @Valid @RequestBody ReunionDto dto, Principal principal) {
		return suiviService.ajouterReunion(id, dto, principal.getName());
	}

	@PutMapping("/reunions/{id}")
	public ReunionDto modifierReunion(@PathVariable Long id, @Valid @RequestBody ReunionDto dto, Principal principal) {
		return suiviService.modifierReunion(id, dto, principal.getName());
	}

	@DeleteMapping("/reunions/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimerReunion(@PathVariable Long id, Principal principal) {
		suiviService.supprimerReunion(id, principal.getName());
	}

	@PostMapping("/stages/{id}/observations")
	@ResponseStatus(HttpStatus.CREATED)
	public ObservationDto ajouterObservation(@PathVariable Long id, @Valid @RequestBody ObservationDto dto,
			Principal principal) {
		return suiviService.ajouterObservation(id, dto, principal.getName());
	}

	@PutMapping("/etapes/{id}/valider")
	public EtapeDto validerEtape(@PathVariable Long id, Principal principal) {
		return suiviService.validerEtape(id, principal.getName());
	}
}
