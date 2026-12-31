package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.iit.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long> {

	// retourner les stages encadrés par un enseignant, selon son login
	List<Stage> findByEncadrantUtilisateurUsername(String username);

	// retourner le stage d'un étudiant, selon son login
	Optional<Stage> findByEtudiantUtilisateurUsername(String username);

	boolean existsByEtudiantId(Long id);

	boolean existsByEncadrantId(Long id);

	boolean existsByEntrepriseId(Long id);

	Optional<Stage> findByEtudiantId(Long id);

	// compter les stages par statut, par entreprise et par enseignant
	@Query("select s.statut as libelle, count(s) as total from Stage s group by s.statut")
	List<Statistique> compterParStatut();

	@Query("select s.entreprise.raisonSociale as libelle, count(s) as total from Stage s"
			+ " group by s.entreprise.id, s.entreprise.raisonSociale order by count(s) desc")
	List<Statistique> compterParEntreprise();

	@Query("select concat(e.prenom, ' ', e.nom) as libelle, count(s) as total from Stage s join s.encadrant e"
			+ " group by e.id, e.prenom, e.nom order by count(s) desc")
	List<Statistique> compterParEnseignant();

	long countByEncadrantIsNull();
}
