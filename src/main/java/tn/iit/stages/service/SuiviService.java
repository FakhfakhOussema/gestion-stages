package tn.iit.stages.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Etape;
import tn.iit.stages.model.Stage;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;

@Service
@Transactional
public class SuiviService {

	private static final String[] ETAPES = { "Cahier des charges", "Conception", "Réalisation", "Rapport final" };

	private final EtapeRepository etapeRepos;
	private final ReunionRepository reunionRepos;
	private final ObservationRepository observationRepos;
	private final AvancementRepository avancementRepos;
	private final LivrableRepository livrableRepos;

	public SuiviService(EtapeRepository etapeRepos, ReunionRepository reunionRepos,
			ObservationRepository observationRepos, AvancementRepository avancementRepos,
			LivrableRepository livrableRepos) {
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
}
