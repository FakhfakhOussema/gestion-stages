package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.model.Stage;

public interface StageRepository extends JpaRepository<Stage, Long> {

	// stages encadrés par l'enseignant connecté
	List<Stage> findByEncadrantUtilisateurUsername(String username);

	// stage de l'étudiant connecté
	Optional<Stage> findByEtudiantUtilisateurUsername(String username);

	boolean existsByEtudiantId(Long id);

	boolean existsByEncadrantId(Long id);

	boolean existsByEntrepriseId(Long id);
}
