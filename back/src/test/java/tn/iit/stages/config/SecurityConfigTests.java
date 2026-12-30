package tn.iit.stages.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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
	@WithMockUser(roles = "ENSEIGNANT")
	void lesPagesDuFrontNeSontPasDansLeBack() throws Exception {
		mvc.perform(get("/enseignant/index.html")).andExpect(status().isNotFound());
		mvc.perform(get("/js/commun.js")).andExpect(status().isNotFound());
	}

	@Test
	void lesPagesThymeleafOntLeurStyleSansLeFront() throws Exception {
		mvc.perform(get("/login")).andExpect(status().isOk());
		mvc.perform(get("/ssr/css/style.css")).andExpect(status().isOk());
		mvc.perform(get("/ssr/js/admin.js")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "ETUDIANT")
	void sansLeFrontLetudiantEstOrienteVersSonEspace() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("espaceFront"));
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
		mvc.perform(get("/").header("X-Forwarded-Host", "localhost:3000")).andExpect(redirectedUrl("/enseignant/index.html"));
		mvc.perform(get("/admin")).andExpect(status().isForbidden());
		mvc.perform(get("/api/etudiant/stage")).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ETUDIANT")
	void letudiantNOuvreQueSonEspace() throws Exception {
		mvc.perform(get("/").header("X-Forwarded-Host", "localhost:3000")).andExpect(redirectedUrl("/etudiant/index.html"));
		mvc.perform(get("/admin")).andExpect(status().isForbidden());
		mvc.perform(get("/api/enseignant/stages")).andExpect(status().isForbidden());
	}
}
