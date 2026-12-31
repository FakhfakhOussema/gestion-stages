package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Role;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class EtudiantService {

	private final EtudiantRepository etudiantRepos;
	private final StageRepository stageRepos;
	private final CompteService compteService;

	public EtudiantService(EtudiantRepository etudiantRepos, StageRepository stageRepos, CompteService compteService) {
		this.etudiantRepos = etudiantRepos;
		this.stageRepos = stageRepos;
		this.compteService = compteService;
	}

	// rechercher par nom ou prénom, ou retourner tous les étudiants si le mot clé est vide
	public List<Etudiant> chercher(String motCle) {
		return etudiantRepos.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(motCle, motCle);
	}

	public Etudiant trouver(Long id) {
		return etudiantRepos.findById(id).orElseThrow(() -> new IntrouvableException("Étudiant introuvable"));
	}

	public void enregistrer(Etudiant saisie, String username, String password) {
		if (saisie.getId() == null) {
			saisie.setUtilisateur(compteService.creer(username, password, Role.ETUDIANT));
			etudiantRepos.save(saisie);
			return;
		}
		Etudiant etudiant = trouver(saisie.getId());
		compteService.modifier(etudiant.getUtilisateur(), username, password);
		etudiant.setNom(saisie.getNom());
		etudiant.setPrenom(saisie.getPrenom());
		etudiant.setEmail(saisie.getEmail());
		etudiant.setClasse(saisie.getClasse());
	}

	public void supprimer(Long id) {
		if (stageRepos.existsByEtudiantId(id))
			throw new GestionException("Cet étudiant est lié à un stage : supprimez ou modifiez d'abord le stage");
		etudiantRepos.delete(trouver(id));
	}
}
