package tn.iit.stages.rest;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Role;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.SuiviService;

// Prépare un stage encadré par "prof" et suivi par "sarra". Tout est annulé après chaque test.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class ApiTestBase {

	@Autowired
	protected MockMvc mvc;
	@Autowired
	protected SuiviService suiviService;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;
	@Autowired
	private StageRepository stageRepos;

	protected Stage stage;

	@BeforeEach
	void creerStage() {
		stage = new Stage();
		stage.setSujet("Application de gestion");
		stage.setDateDebut(LocalDate.of(2027, 2, 1));
		stage.setDateFin(LocalDate.of(2027, 5, 31));
		stage.setEtudiant(etudiantRepos.save(new Etudiant("Ben Ali", "Sarra", "sarra@example.com", "GL3",
				new Utilisateur("sarra", "secret", Role.ETUDIANT))));
		stage.setEncadrant(enseignantRepos.save(new Enseignant("Trabelsi", "Karim", "karim@example.com", "Java",
				new Utilisateur("prof", "secret", Role.ENSEIGNANT))));
		stage.setEntreprise(entrepriseRepos.save(new Entreprise("Société Démo", null, null, null)));
		stageRepos.save(stage);
		suiviService.creerEtapesParDefaut(stage);
	}
}
