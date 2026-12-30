package tn.iit.stages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tn.iit.stages.model.Livrable;

// la date est fixée par le serveur
public record LivrableDto(Long id,
		@NotBlank(message = "Le titre est obligatoire")
		@Size(max = 150, message = "Le titre est limité à 150 caractères") String titre,
		@NotBlank(message = "Le lien est obligatoire")
		@Size(max = 255, message = "Le lien est limité à 255 caractères")
		@Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://") String lien,
		LocalDate dateDepot) {

	public static LivrableDto de(Livrable l) {
		return new LivrableDto(l.getId(), l.getTitre(), l.getLien(), l.getDateDepot());
	}
}
