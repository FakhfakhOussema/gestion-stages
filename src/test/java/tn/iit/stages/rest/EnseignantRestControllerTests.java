package tn.iit.stages.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import tn.iit.stages.dto.ReunionDto;

@WithMockUser(username = "prof", roles = "ENSEIGNANT")
class EnseignantRestControllerTests extends ApiTestBase {

	private static final String API = "/api/enseignant";

	@Test
	void lenseignantVoitSesStages() throws Exception {
		mvc.perform(get(API + "/stages")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].etudiant").value("Sarra Ben Ali"));
		mvc.perform(get(API + "/stages/" + stage.getId())).andExpect(status().isOk())
				.andExpect(jsonPath("$.stage.entreprise").value("Société Démo"))
				.andExpect(jsonPath("$.etapes.length()").value(4));
	}

	@Test
	void gererUneReunion() throws Exception {
		mvc.perform(post(API + "/stages/" + stage.getId() + "/reunions").contentType(MediaType.APPLICATION_JSON)
				.content("{\"dateHeure\":\"2027-02-10T10:00\",\"sujet\":\"Lancement\"}"))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber());
		Long id = suiviService.suiviPourEncadrant(stage.getId(), "prof").reunions().get(0).id();

		mvc.perform(put(API + "/reunions/" + id).contentType(MediaType.APPLICATION_JSON)
				.content("{\"dateHeure\":\"2027-02-11T14:30\",\"sujet\":\"Lancement\",\"compteRendu\":\"Validé\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.compteRendu").value("Validé"));
		mvc.perform(delete(API + "/reunions/" + id)).andExpect(status().isNoContent());
		mvc.perform(get(API + "/stages/" + stage.getId())).andExpect(jsonPath("$.reunions").isEmpty());
	}

	@Test
	void ajouterUneRecommandationEtValiderUneEtape() throws Exception {
		mvc.perform(post(API + "/stages/" + stage.getId() + "/observations").contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"RECOMMANDATION\",\"contenu\":\"Ajouter des tests\"}"))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.date").isNotEmpty());

		Long etape = suiviService.suiviPourEncadrant(stage.getId(), "prof").etapes().get(0).id();
		mvc.perform(put(API + "/etapes/" + etape + "/valider")).andExpect(status().isOk())
				.andExpect(jsonPath("$.validee").value(true))
				.andExpect(jsonPath("$.dateValidation").isNotEmpty());
	}

	@Test
	void uneDonneeInvalideRenvoie400() throws Exception {
		mvc.perform(post(API + "/stages/" + stage.getId() + "/reunions").contentType(MediaType.APPLICATION_JSON)
				.content("{\"dateHeure\":\"2027-02-10T10:00\",\"sujet\":\"\"}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Le sujet est obligatoire"));
		mvc.perform(post(API + "/stages/" + stage.getId() + "/observations").contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"INCONNU\",\"contenu\":\"Texte\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void unStageInconnuRenvoie404() throws Exception {
		mvc.perform(get(API + "/stages/999999")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Stage introuvable"));
	}

	@Test
	@WithMockUser(username = "autre", roles = "ENSEIGNANT")
	void unAutreEnseignantRecoit403() throws Exception {
		Long etape = suiviService.suiviPourEncadrant(stage.getId(), "prof").etapes().get(0).id();
		Long reunion = suiviService.ajouterReunion(stage.getId(),
				new ReunionDto(null, stage.getDateDebut().atTime(10, 0), "Lancement", null), "prof").id();

		mvc.perform(get(API + "/stages")).andExpect(jsonPath("$").isEmpty());
		mvc.perform(get(API + "/stages/" + stage.getId())).andExpect(status().isForbidden());
		mvc.perform(put(API + "/etapes/" + etape + "/valider")).andExpect(status().isForbidden());
		mvc.perform(delete(API + "/reunions/" + reunion)).andExpect(status().isForbidden());
	}
}
