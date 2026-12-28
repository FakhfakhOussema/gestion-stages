package tn.iit.stages.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.model.Reunion;

public record ReunionDto(Long id,
		@NotNull(message = "La date est obligatoire") LocalDateTime dateHeure,
		@NotBlank(message = "Le sujet est obligatoire")
		@Size(max = 150, message = "Le sujet est limité à 150 caractères") String sujet,
		@Size(max = 1000, message = "Le compte rendu est limité à 1000 caractères") String compteRendu) {

	public static ReunionDto de(Reunion r) {
		return new ReunionDto(r.getId(), r.getDateHeure(), r.getSujet(), r.getCompteRendu());
	}
}
