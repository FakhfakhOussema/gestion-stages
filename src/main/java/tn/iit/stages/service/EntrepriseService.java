package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Entreprise;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class EntrepriseService {

	private final EntrepriseRepository entrepriseRepos;
	private final StageRepository stageRepos;

	public EntrepriseService(EntrepriseRepository entrepriseRepos, StageRepository stageRepos) {
		this.entrepriseRepos = entrepriseRepos;
		this.stageRepos = stageRepos;
	}

	public List<Entreprise> lister() {
		return entrepriseRepos.findAll();
	}

	public Entreprise trouver(Long id) {
		return entrepriseRepos.findById(id).orElseThrow(() -> new IntrouvableException("Entreprise introuvable"));
	}

	public void enregistrer(Entreprise saisie) {
		// modification : vérifier que l'élément existe
		if (saisie.getId() != null)
			trouver(saisie.getId());
		entrepriseRepos.save(saisie);
	}

	public void supprimer(Long id) {
		if (stageRepos.existsByEntrepriseId(id))
			throw new GestionException("Cette entreprise est liée à un stage : supprimez ou modifiez d'abord le stage");
		entrepriseRepos.delete(trouver(id));
	}
}
