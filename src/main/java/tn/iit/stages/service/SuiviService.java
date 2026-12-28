package tn.iit.stages.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.dto.AvancementDto;
import tn.iit.stages.dto.EtapeDto;
import tn.iit.stages.dto.LivrableDto;
import tn.iit.stages.dto.ObservationDto;
import tn.iit.stages.dto.ReunionDto;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.dto.SuiviDto;
import tn.iit.stages.model.Avancement;
import tn.iit.stages.model.Etape;
import tn.iit.stages.model.Livrable;
import tn.iit.stages.model.Observation;
import tn.iit.stages.model.Reunion;
import tn.iit.stages.model.Stage;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class SuiviService {

	private static final String[] ETAPES = { "Cahier des charges", "Conception", "Réalisation", "Rapport final" };

	private final StageRepository stageRepos;
	private final EtapeRepository etapeRepos;
	private final ReunionRepository reunionRepos;
	private final ObservationRepository observationRepos;
	private final AvancementRepository avancementRepos;
	private final LivrableRepository livrableRepos;

	public SuiviService(StageRepository stageRepos, EtapeRepository etapeRepos, ReunionRepository reunionRepos,
			ObservationRepository observationRepos, AvancementRepository avancementRepos,
			LivrableRepository livrableRepos) {
		this.stageRepos = stageRepos;
		this.etapeRepos = etapeRepos;
		this.reunionRepos = reunionRepos;
		this.observationRepos = observationRepos;
		this.avancementRepos = avancementRepos;
		this.livrableRepos = livrableRepos;
	}

	// appelée juste après l'enregistrement d'un nouveau stage
	public void creerEtapesParDefaut(Stage stage) {
		for (int i = 0; i < ETAPES.length; i++) {
			etapeRepos.save(new Etape(ETAPES[i], i + 1, stage));
		}
	}

	// appelée juste avant la suppression d'un stage
	public void supprimerSuivi(Stage stage) {
		etapeRepos.deleteByStageId(stage.getId());
		reunionRepos.deleteByStageId(stage.getId());
		observationRepos.deleteByStageId(stage.getId());
		avancementRepos.deleteByStageId(stage.getId());
		livrableRepos.deleteByStageId(stage.getId());
	}

	// ---- Espace enseignant ----

	public List<StageDto> stagesEncadres(String login) {
		return stageRepos.findByEncadrantUtilisateurUsername(login).stream().map(StageDto::de).toList();
	}

	public SuiviDto suiviPourEncadrant(Long stageId, String login) {
		return suivi(stageEncadre(stageId, login));
	}

	public ReunionDto ajouterReunion(Long stageId, ReunionDto dto, String login) {
		Stage stage = stageEncadre(stageId, login);
		return ReunionDto.de(reunionRepos.save(new Reunion(dto.dateHeure(), dto.sujet(), dto.compteRendu(), stage)));
	}

	public ReunionDto modifierReunion(Long id, ReunionDto dto, String login) {
		Reunion reunion = reunionEncadree(id, login);
		reunion.setDateHeure(dto.dateHeure());
		reunion.setSujet(dto.sujet());
		reunion.setCompteRendu(dto.compteRendu());
		return ReunionDto.de(reunion);
	}

	public void supprimerReunion(Long id, String login) {
		reunionRepos.delete(reunionEncadree(id, login));
	}

	public ObservationDto ajouterObservation(Long stageId, ObservationDto dto, String login) {
		Stage stage = stageEncadre(stageId, login);
		return ObservationDto.de(observationRepos
				.save(new Observation(LocalDate.now(), dto.type(), dto.contenu(), stage)));
	}

	public EtapeDto validerEtape(Long id, String login) {
		Etape etape = etapeRepos.findById(id).orElseThrow(() -> new IntrouvableException("Étape introuvable"));
		verifierEncadrant(etape.getStage(), login);
		// une étape déjà validée garde sa première date
		if (!etape.isValidee()) {
			etape.setValidee(true);
			etape.setDateValidation(LocalDate.now());
		}
		return EtapeDto.de(etape);
	}

	// ---- Espace étudiant ----

	public SuiviDto suiviPourEtudiant(String login) {
		return suivi(stageDeLEtudiant(login));
	}

	public AvancementDto declarerAvancement(AvancementDto dto, String login) {
		Stage stage = stageDeLEtudiant(login);
		return AvancementDto.de(avancementRepos
				.save(new Avancement(LocalDate.now(), dto.pourcentage(), dto.description(), stage)));
	}

	public LivrableDto deposerLivrable(LivrableDto dto, String login) {
		Stage stage = stageDeLEtudiant(login);
		return LivrableDto.de(livrableRepos.save(new Livrable(dto.titre(), dto.lien(), LocalDate.now(), stage)));
	}

	// ---- Méthodes internes ----

	private Stage stageDeLEtudiant(String login) {
		return stageRepos.findByEtudiantUtilisateurUsername(login)
				.orElseThrow(() -> new IntrouvableException("Aucun stage ne vous est encore attribué"));
	}

	private Stage stageEncadre(Long id, String login) {
		Stage stage = stageRepos.findById(id).orElseThrow(() -> new IntrouvableException("Stage introuvable"));
		verifierEncadrant(stage, login);
		return stage;
	}

	private Reunion reunionEncadree(Long id, String login) {
		Reunion reunion = reunionRepos.findById(id)
				.orElseThrow(() -> new IntrouvableException("Réunion introuvable"));
		verifierEncadrant(reunion.getStage(), login);
		return reunion;
	}

	// un enseignant n'accède qu'aux stages qu'il encadre
	private void verifierEncadrant(Stage stage, String login) {
		if (stage.getEncadrant() == null || stage.getEncadrant().getUtilisateur() == null
				|| !stage.getEncadrant().getUtilisateur().getUsername().equals(login)) {
			throw new AccessDeniedException("Vous n'encadrez pas ce stage");
		}
	}

	private SuiviDto suivi(Stage stage) {
		Long id = stage.getId();
		return new SuiviDto(StageDto.de(stage),
				etapeRepos.findByStageIdOrderByOrdre(id).stream().map(EtapeDto::de).toList(),
				reunionRepos.findByStageIdOrderByDateHeure(id).stream().map(ReunionDto::de).toList(),
				observationRepos.findByStageIdOrderByDateDescIdDesc(id).stream().map(ObservationDto::de).toList(),
				avancementRepos.findByStageIdOrderByDateDescIdDesc(id).stream().map(AvancementDto::de).toList(),
				livrableRepos.findByStageIdOrderByDateDepotDescIdDesc(id).stream().map(LivrableDto::de).toList());
	}
}
