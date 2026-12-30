package tn.iit.stages.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

class CompteRestControllerTests extends ApiTestBase {

	@Test
	@WithMockUser(username = "sarra", roles = "ETUDIANT")
	void chacunVoitSonNomEtSonRole() throws Exception {
		mvc.perform(get("/api/compte")).andExpect(status().isOk())
				.andExpect(jsonPath("$.nom").value("Sarra Ben Ali"))
				.andExpect(jsonPath("$.role").value("ETUDIANT"));
	}

	@Test
	void sansConnexionLeCompteEstRefuse() throws Exception {
		mvc.perform(get("/api/compte")).andExpect(status().isUnauthorized());
	}
}
