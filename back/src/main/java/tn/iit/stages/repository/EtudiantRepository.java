package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

	// rechercher les étudiants par nom ou par prénom
	List<Etudiant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);

	Optional<Etudiant> findByUtilisateurUsername(String username);
}
