package tn.iit.stages.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.repository.EntrepriseRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class AdminEntreprisesTests {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private EntrepriseRepository entrepriseRepos;

	@Test
	void ajouterModifierSupprimerUneEntreprise() throws Exception {
		mvc.perform(post("/admin/entreprises").param("raisonSociale", "Sfax Soft"))
				.andExpect(redirectedUrl("/admin/entreprises"));
		String id = entrepriseRepos.findAll().get(0).getId().toString();
		mvc.perform(post("/admin/entreprises").param("id", id).param("raisonSociale", "Tunis Soft"));
		mvc.perform(get("/admin/entreprises")).andExpect(content().string(containsString("Tunis Soft")));
		mvc.perform(get("/admin/entreprises/" + id)).andExpect(content().string(containsString("Tunis Soft")));
		mvc.perform(post("/admin/entreprises/" + id + "/supprimer"));
		assertThat(entrepriseRepos.count()).isZero();
	}

	@Test
	void laRaisonSocialeEstObligatoire() throws Exception {
		mvc.perform(post("/admin/entreprises").param("raisonSociale", ""))
				.andExpect(content().string(containsString("La raison sociale est obligatoire")));
	}
}
