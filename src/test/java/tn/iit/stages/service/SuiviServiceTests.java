package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import jakarta.validation.ConstraintViolationException;
import tn.iit.stages.model.Avancement;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etape;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Livrable;
import tn.iit.stages.model.Observation;
import tn.iit.stages.model.Reunion;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.TypeObservation;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;

@DataJpaTest
@Import(SuiviService.class)
class SuiviServiceTests {

	@Autowired
	private SuiviService suiviService;
	@Autowired
	private StageRepository stageRepos;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;
	@Autowired
	private EtapeRepository etapeRepos;
	@Autowired
	private ReunionRepository reunionRepos;
	@Autowired
	private ObservationRepository observationRepos;
	@Autowired
	private AvancementRepository avancementRepos;
	@Autowired
	private LivrableRepository livrableRepos;

	private Stage stage;

	@BeforeEach
	void creerStage() {
		stage = new Stage();
		stage.setSujet("Application de gestion");
		stage.setDateDebut(LocalDate.of(2027, 2, 1));
		stage.setDateFin(LocalDate.of(2027, 5, 31));
		stage.setEtudiant(etudiantRepos.save(new Etudiant("Ben Ali", "Sarra", "sarra@example.com", "GL3", null)));
		stage.setEntreprise(entrepriseRepos.save(new Entreprise("Société Démo", null, null, null)));
		stageRepos.save(stage);
	}

	@Test
	void unNouveauStageAQuatreEtapesNonValidees() {
		suiviService.creerEtapesParDefaut(stage);

		assertThat(etapeRepos.findByStageIdOrderByOrdre(stage.getId())).extracting(Etape::getIntitule)
				.containsExactly("Cahier des charges", "Conception", "Réalisation", "Rapport final");
		assertThat(etapeRepos.findAll()).noneMatch(Etape::isValidee);
	}

	@Test
	void unStageSuiviPeutEtreSupprime() {
		LocalDate date = LocalDate.of(2027, 2, 10);
		suiviService.creerEtapesParDefaut(stage);
		reunionRepos.save(new Reunion(LocalDateTime.of(2027, 2, 10, 10, 0), "Lancement", null, stage));
		observationRepos.save(new Observation(date, TypeObservation.OBSERVATION, "Bon démarrage", stage));
		avancementRepos.save(new Avancement(date, 20, "Conception commencée", stage));
		livrableRepos.save(new Livrable("Rapport", "https://example.com/rapport.pdf", date, stage));

		suiviService.supprimerSuivi(stage);
		stageRepos.delete(stage);
		stageRepos.flush();

		assertThat(stageRepos.count()).isZero();
		assertThat(etapeRepos.count()).isZero();
		assertThat(livrableRepos.count()).isZero();
	}

	@Test
	void lesDonneesInvalidesSontRefusees() {
		LocalDate date = LocalDate.of(2027, 2, 10);
		assertThatThrownBy(() -> avancementRepos.saveAndFlush(new Avancement(date, 120, "Trop", stage)))
				.isInstanceOf(ConstraintViolationException.class);
		assertThatThrownBy(() -> livrableRepos.saveAndFlush(new Livrable("Lien", "javascript:alert(1)", date, stage)))
				.isInstanceOf(ConstraintViolationException.class);
	}
}
