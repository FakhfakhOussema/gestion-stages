package tn.iit.stages.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Stage;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class StageService {

	private final StageRepository stageRepos;
	private final EnseignantRepository enseignantRepos;
	private final SuiviService suiviService;

	public StageService(StageRepository stageRepos, EnseignantRepository enseignantRepos, SuiviService suiviService) {
		this.stageRepos = stageRepos;
		this.enseignantRepos = enseignantRepos;
		this.suiviService = suiviService;
	}

	public List<Stage> lister() {
		return stageRepos.findAll();
	}

	public Stage trouver(Long id) {
		return stageRepos.findById(id).orElseThrow(() -> new IntrouvableException("Stage introuvable"));
	}

	public void enregistrer(Stage stage) {
		if (stage.getDateFin().isBefore(stage.getDateDebut()))
			throw new GestionException("La date de fin doit être après la date de début");
		// vérifier que l'étudiant n'a pas déjà un stage
		stageRepos.findByEtudiantId(stage.getEtudiant().getId()).ifPresent(existant -> {
			if (!existant.getId().equals(stage.getId()))
				throw new GestionException("Cet étudiant a déjà un stage");
		});
		if (stage.getId() == null) {
			stageRepos.save(stage);
			// créer les étapes de suivi du nouveau stage
			suiviService.creerEtapesParDefaut(stage);
		} else {
			trouver(stage.getId());
			stageRepos.save(stage);
		}
	}

	// affecter un enseignant au stage, ou retirer l'encadrant si l'id est null
	public void affecter(Long stageId, Long enseignantId) {
		Stage stage = trouver(stageId);
		if (enseignantId == null)
			stage.setEncadrant(null);
		else
			stage.setEncadrant(enseignantRepos.findById(enseignantId)
					.orElseThrow(() -> new IntrouvableException("Enseignant introuvable")));
	}

	public void supprimer(Long id) {
		Stage stage = trouver(id);
		suiviService.supprimerSuivi(stage);
		stageRepos.delete(stage);
	}

	public Map<String, Object> statistiques() {
		return Map.of("total", stageRepos.count(),
				"sansEncadrant", stageRepos.countByEncadrantIsNull(),
				"parStatut", stageRepos.compterParStatut(),
				"parEntreprise", stageRepos.compterParEntreprise(),
				"parEnseignant", stageRepos.compterParEnseignant());
	}
}
