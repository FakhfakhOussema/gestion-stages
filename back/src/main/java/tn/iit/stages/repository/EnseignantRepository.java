package tn.iit.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.model.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

	Optional<Enseignant> findByUtilisateurUsername(String username);
}
