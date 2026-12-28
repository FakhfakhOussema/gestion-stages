package tn.iit.stages.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import tn.iit.stages.dto.ObservationDto;
import tn.iit.stages.model.TypeObservation;

@WithMockUser(username = "sarra", roles = "ETUDIANT")
class EtudiantRestControllerTests extends ApiTestBase {

	private static final String API = "/api/etudiant";

	@Test
	void letudiantVoitSonStageEtLesObservations() throws Exception {
		suiviService.ajouterObservation(stage.getId(),
				new ObservationDto(null, null, TypeObservation.OBSERVATION, "Bon démarrage"), "prof");

		mvc.perform(get(API + "/stage")).andExpect(status().isOk())
				.andExpect(jsonPath("$.stage.sujet").value("Application de gestion"))
				.andExpect(jsonPath("$.stage.encadrant").value("Karim Trabelsi"));
		mvc.perform(get(API + "/observations")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].contenu").value("Bon démarrage"));
	}

	@Test
	void declarerUnAvancementEtDeposerUnLivrable() throws Exception {
		mvc.perform(post(API + "/avancements").contentType(MediaType.APPLICATION_JSON)
				.content("{\"pourcentage\":40,\"description\":\"Conception terminée\"}"))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.date").isNotEmpty());
		mvc.perform(post(API + "/livrables").contentType(MediaType.APPLICATION_JSON)
				.content("{\"titre\":\"Rapport\",\"lien\":\"https://example.com/rapport.pdf\"}"))
				.andExpect(status().isCreated());

		mvc.perform(get(API + "/stage")).andExpect(jsonPath("$.avancements[0].pourcentage").value(40))
				.andExpect(jsonPath("$.livrables[0].titre").value("Rapport"));
	}

	@Test
	void uneDonneeInvalideRenvoie400() throws Exception {
		mvc.perform(post(API + "/avancements").contentType(MediaType.APPLICATION_JSON)
				.content("{\"pourcentage\":120,\"description\":\"Trop\"}")).andExpect(status().isBadRequest());
		mvc.perform(post(API + "/livrables").contentType(MediaType.APPLICATION_JSON)
				.content("{\"titre\":\"Rapport\",\"lien\":\"javascript:alert(1)\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Le lien doit commencer par http:// ou https://"));
	}

	@Test
	@WithMockUser(username = "nouveau", roles = "ETUDIANT")
	void unEtudiantSansStageRecoit404() throws Exception {
		mvc.perform(get(API + "/stage")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Aucun stage ne vous est encore attribué"));
	}
}
