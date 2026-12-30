package tn.iit.stages.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Role;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class AdminStagesTests {

	@Autowired
	private MockMvc mvc;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;
	@Autowired
	private StageRepository stageRepos;
	@Autowired
	private EtapeRepository etapeRepos;

	private Etudiant etudiant;
	private Enseignant enseignant;
	private Entreprise entreprise;

	@BeforeEach
	void preparer() {
		etudiant = etudiantRepos.save(new Etudiant("Ben Salah", "Mariem", "m@example.com", "GL3",
				new Utilisateur("mariem", "x", Role.ETUDIANT)));
		enseignant = enseignantRepos.save(new Enseignant("Gharbi", "Karim", "k@example.com", "Java",
				new Utilisateur("karim", "x", Role.ENSEIGNANT)));
		entreprise = entrepriseRepos.save(new Entreprise("Sfax Soft", "Sfax", "c@example.com", "74000000"));
	}

	private MockHttpServletRequestBuilder stage(String debut, String fin) {
		return post("/admin/stages").param("sujet", "Gestion de stock").param("dateDebut", debut).param("dateFin", fin)
				.param("statut", "PREVU").param("etudiant", etudiant.getId().toString())
				.param("entreprise", entreprise.getId().toString()).param("encadrant", "");
	}

	private Stage creer() throws Exception {
		mvc.perform(stage("2027-02-01", "2027-05-31")).andExpect(redirectedUrl("/admin/stages"));
		return stageRepos.findByEtudiantId(etudiant.getId()).orElseThrow();
	}

	@Test
	void creerUnStageCreeAussiSesEtapes() throws Exception {
		creer();
		assertThat(etapeRepos.count()).isEqualTo(4);
		// un second stage pour le même étudiant est refusé
		mvc.perform(stage("2027-02-01", "2027-05-31")).andExpect(content().string(containsString("a déjà un stage")));
	}

	@Test
	void lesDatesInverseesSontRefusees() throws Exception {
		mvc.perform(stage("2027-05-31", "2027-02-01")).andExpect(content().string(containsString("après la date de début")));
	}

	@Test
	void affecterUnEncadrantPuisVoirLesStatistiques() throws Exception {
		Stage stage = creer();
		mvc.perform(post("/admin/stages/" + stage.getId() + "/encadrant").param("enseignantId", enseignant.getId().toString()));
		assertThat(stageRepos.findByEncadrantUtilisateurUsername("karim")).hasSize(1);
		mvc.perform(get("/admin/stages")).andExpect(content().string(containsString("Gestion de stock")));
		// le formulaire garde l'étudiant sélectionné
		mvc.perform(get("/admin/stages/" + stage.getId())).andExpect(content().string(
				containsString("value=\"" + etudiant.getId() + "\" selected=\"selected\">Mariem Ben Salah")));
		mvc.perform(get("/admin/statistiques")).andExpect(content().string(containsString("Karim Gharbi")));
	}

	@Test
	void unEtudiantAvecUnStageNEstPasSupprime() throws Exception {
		Stage stage = creer();
		mvc.perform(post("/admin/etudiants/" + etudiant.getId() + "/supprimer")).andExpect(flash().attributeExists("erreur"));
		// après la suppression du stage et de son suivi, c'est possible
		mvc.perform(post("/admin/stages/" + stage.getId() + "/supprimer"));
		mvc.perform(post("/admin/etudiants/" + etudiant.getId() + "/supprimer")).andExpect(flash().attributeExists("message"));
		assertThat(etapeRepos.count()).isZero();
		assertThat(etudiantRepos.count()).isZero();
	}
}
