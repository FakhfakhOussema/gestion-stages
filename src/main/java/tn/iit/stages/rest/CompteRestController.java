package tn.iit.stages.rest;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.service.CompteService;

// Accessible aux trois rôles, uniquement pour son propre compte
@RestController
@RequestMapping("/api/compte")
public class CompteRestController {

	private final CompteService compteService;

	public CompteRestController(CompteService compteService) {
		this.compteService = compteService;
	}

	@GetMapping
	public CompteDto compte(Principal principal) {
		return compteService.connecte(principal.getName());
	}
}
