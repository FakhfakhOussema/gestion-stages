package tn.iit.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.model.Observation;
import tn.iit.stages.model.TypeObservation;

// la date est fixée par le serveur
public record ObservationDto(Long id, LocalDate date,
		@NotNull(message = "Le type est obligatoire") TypeObservation type,
		@NotBlank(message = "Le contenu est obligatoire")
		@Size(max = 1000, message = "Le contenu est limité à 1000 caractères") String contenu) {

	public static ObservationDto de(Observation o) {
		return new ObservationDto(o.getId(), o.getDate(), o.getType(), o.getContenu());
	}
}
