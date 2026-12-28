package tn.iit.stages.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.iit.stages.dto.AvancementDto;
import tn.iit.stages.dto.LivrableDto;
import tn.iit.stages.dto.ObservationDto;
import tn.iit.stages.dto.SuiviDto;
import tn.iit.stages.service.SuiviService;

// Le stage est trouvé avec le login de l'étudiant connecté : aucun id à envoyer
@RestController
@RequestMapping("/api/etudiant")
public class EtudiantRestController {

	private final SuiviService suiviService;

	public EtudiantRestController(SuiviService suiviService) {
		this.suiviService = suiviService;
	}

	@GetMapping("/stage")
	public SuiviDto stage(Principal principal) {
		return suiviService.suiviPourEtudiant(principal.getName());
	}

	@GetMapping("/observations")
	public List<ObservationDto> observations(Principal principal) {
		return suiviService.suiviPourEtudiant(principal.getName()).observations();
	}

	@PostMapping("/avancements")
	@ResponseStatus(HttpStatus.CREATED)
	public AvancementDto declarerAvancement(@Valid @RequestBody AvancementDto dto, Principal principal) {
		return suiviService.declarerAvancement(dto, principal.getName());
	}

	@PostMapping("/livrables")
	@ResponseStatus(HttpStatus.CREATED)
	public LivrableDto deposerLivrable(@Valid @RequestBody LivrableDto dto, Principal principal) {
		return suiviService.deposerLivrable(dto, principal.getName());
	}
}
