package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Role;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;
import tn.iit.stages.model.Utilisateur;

@DataJpaTest
class StageRepositoryTests {

	@Autowired
	private StageRepository stageRepos;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;
	@Autowired
	private UtilisateurRepository utilisateurRepos;

	private Stage stage;

	@BeforeEach
	void creerStage() {
		Etudiant etudiant = etudiantRepos.save(new Etudiant("Ben Salah", "Mariem", "mariem@iit.tn", "3GL",
				new Utilisateur("mariem", "secret", Role.ETUDIANT)));
		Enseignant enseignant = enseignantRepos.save(new Enseignant("Trabelsi", "Karim", "karim@iit.tn", "Java",
				new Utilisateur("karim", "secret", Role.ENSEIGNANT)));
		Entreprise entreprise = entrepriseRepos.save(new Entreprise("Sfax Soft", "Sfax", "contact@sfaxsoft.tn", "74000000"));

		stage = new Stage();
		stage.setSujet("Application de gestion");
		stage.setDateDebut(LocalDate.of(2027, 2, 1));
		stage.setDateFin(LocalDate.of(2027, 5, 31));
		stage.setEtudiant(etudiant);
		stage.setEncadrant(enseignant);
		stage.setEntreprise(entreprise);
		stageRepos.saveAndFlush(stage);
	}

	@Test
	void unNouveauStageEstPrevu() {
		assertThat(stageRepos.findById(stage.getId()).orElseThrow().getStatut()).isEqualTo(StatutStage.PREVU);
	}

	@Test
	void trouverLesStagesDeLEncadrant() {
		assertThat(stageRepos.findByEncadrantUtilisateurUsername("karim")).containsExactly(stage);
		assertThat(stageRepos.findByEncadrantUtilisateurUsername("inconnu")).isEmpty();
	}

	@Test
	void trouverLeStageDeLEtudiant() {
		assertThat(stageRepos.findByEtudiantUtilisateurUsername("mariem")).contains(stage);
	}

	@Test
	void leCompteEstEnregistreAvecLEtudiant() {
		assertThat(utilisateurRepos.existsByUsername("mariem")).isTrue();
	}

	@Test
	void rechercherUnEtudiantParNom() {
		assertThat(etudiantRepos.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase("salah", "salah")).hasSize(1);
	}
}
