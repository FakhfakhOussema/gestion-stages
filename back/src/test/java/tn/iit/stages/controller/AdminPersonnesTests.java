package tn.iit.stages.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Role;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class AdminPersonnesTests {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private PasswordEncoder encoder;
	@Autowired
	private EntityManager em;

	private MockHttpServletRequestBuilder etudiant(String nom, String login, String motDePasse) {
		return post("/admin/etudiants").param("nom", nom).param("prenom", "Mariem").param("email", "m@example.com")
				.param("classe", "GL3").param("username", login).param("password", motDePasse);
	}

	private Etudiant dernier() {
		em.flush();
		return etudiantRepos.findAll().get(0);
	}

	@Test
	void ajouterUnEtudiantCreeSonCompte() throws Exception {
		mvc.perform(etudiant("Ben Salah", "mariem", "secret")).andExpect(redirectedUrl("/admin/etudiants"));
		assertThat(dernier().getUtilisateur().getRole()).isEqualTo(Role.ETUDIANT);
		assertThat(encoder.matches("secret", dernier().getUtilisateur().getPassword())).isTrue();
		mvc.perform(get("/admin/etudiants").param("motCle", "salah")).andExpect(content().string(containsString("Ben Salah")));
	}

	@Test
	void unFormulaireInvalideOuUnLoginPrisEstRefuse() throws Exception {
		mvc.perform(etudiant("", "mariem", "secret")).andExpect(content().string(containsString("Le nom est obligatoire")));
		mvc.perform(etudiant("Ben Salah", "admin", "secret")).andExpect(content().string(containsString("déjà utilisé")));
		assertThat(etudiantRepos.count()).isZero();
	}

	@Test
	void modifierSansMotDePasseGardeLAncien() throws Exception {
		mvc.perform(etudiant("Ben Salah", "mariem", "secret"));
		String id = dernier().getId().toString();
		mvc.perform(get("/admin/etudiants/" + id)).andExpect(status().isOk());
		mvc.perform(etudiant("Trabelsi", "mariem2", "").param("id", id)).andExpect(status().is3xxRedirection());
		assertThat(dernier().getNom()).isEqualTo("Trabelsi");
		assertThat(dernier().getUtilisateur().getUsername()).isEqualTo("mariem2");
		assertThat(encoder.matches("secret", dernier().getUtilisateur().getPassword())).isTrue();
	}

	@Test
	void ajouterPuisSupprimerUnEnseignant() throws Exception {
		mvc.perform(post("/admin/enseignants").param("nom", "Gharbi").param("prenom", "Karim")
				.param("email", "k@example.com").param("specialite", "Java").param("username", "karim")
				.param("password", "secret")).andExpect(redirectedUrl("/admin/enseignants"));
		mvc.perform(get("/admin/enseignants")).andExpect(content().string(containsString("Gharbi")));
		Long id = enseignantRepos.findAll().get(0).getId();
		mvc.perform(post("/admin/enseignants/" + id + "/supprimer")).andExpect(redirectedUrl("/admin/enseignants"));
		assertThat(enseignantRepos.count()).isZero();
		mvc.perform(get("/admin/enseignants/" + id)).andExpect(status().isNotFound());
	}
}
