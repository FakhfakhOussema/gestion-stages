package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Role;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class EnseignantService {

	private final EnseignantRepository enseignantRepos;
	private final StageRepository stageRepos;
	private final CompteService compteService;

	public EnseignantService(EnseignantRepository enseignantRepos, StageRepository stageRepos, CompteService compteService) {
		this.enseignantRepos = enseignantRepos;
		this.stageRepos = stageRepos;
		this.compteService = compteService;
	}

	public List<Enseignant> lister() {
		return enseignantRepos.findAll();
	}

	public Enseignant trouver(Long id) {
		return enseignantRepos.findById(id).orElseThrow(() -> new IntrouvableException("Enseignant introuvable"));
	}

	public void enregistrer(Enseignant saisie, String username, String password) {
		if (saisie.getId() == null) {
			saisie.setUtilisateur(compteService.creer(username, password, Role.ENSEIGNANT));
			enseignantRepos.save(saisie);
			return;
		}
		Enseignant enseignant = trouver(saisie.getId());
		compteService.modifier(enseignant.getUtilisateur(), username, password);
		enseignant.setNom(saisie.getNom());
		enseignant.setPrenom(saisie.getPrenom());
		enseignant.setEmail(saisie.getEmail());
		enseignant.setSpecialite(saisie.getSpecialite());
	}

	public void supprimer(Long id) {
		if (stageRepos.existsByEncadrantId(id))
			throw new GestionException("Cet enseignant est lié à un stage : supprimez ou modifiez d'abord le stage");
		enseignantRepos.delete(trouver(id));
	}
}
