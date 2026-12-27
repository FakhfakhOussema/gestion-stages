package tn.iit.stages.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void ladministrateurSeConnecte() throws Exception {
		mvc.perform(formLogin().user("admin").password("admin")).andExpect(authenticated().withRoles("ADMIN"));
		mvc.perform(formLogin().user("admin").password("faux")).andExpect(unauthenticated());
	}

	@Test
	void sansConnexionLaPageRedirigeEtLApiRenvoie401() throws Exception {
		mvc.perform(get("/admin")).andExpect(redirectedUrlPattern("**/login"));
		mvc.perform(get("/api/etudiant/stage")).andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void ladministrateurOuvreSonEspace() throws Exception {
		mvc.perform(get("/")).andExpect(redirectedUrl("/admin"));
		mvc.perform(get("/admin")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "ENSEIGNANT")
	void lenseignantNOuvreQueSonEspace() throws Exception {
		mvc.perform(get("/")).andExpect(redirectedUrl("/enseignant/index.html"));
		mvc.perform(get("/admin")).andExpect(status().isForbidden());
		mvc.perform(get("/api/etudiant/stage")).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ETUDIANT")
	void letudiantNOuvreQueSonEspace() throws Exception {
		mvc.perform(get("/")).andExpect(redirectedUrl("/etudiant/index.html"));
		mvc.perform(get("/admin")).andExpect(status().isForbidden());
		mvc.perform(get("/api/enseignant/stages")).andExpect(status().isForbidden());
	}
}
