package tn.iit.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.model.Avancement;

// la date est fixée par le serveur
public record AvancementDto(Long id, LocalDate date,
		@NotNull(message = "Le pourcentage est obligatoire")
		@Min(value = 0, message = "Le pourcentage est entre 0 et 100")
		@Max(value = 100, message = "Le pourcentage est entre 0 et 100") Integer pourcentage,
		@NotBlank(message = "La description est obligatoire")
		@Size(max = 1000, message = "La description est limitée à 1000 caractères") String description) {

	public static AvancementDto de(Avancement a) {
		return new AvancementDto(a.getId(), a.getDate(), a.getPourcentage(), a.getDescription());
	}
}
