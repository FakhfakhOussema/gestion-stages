package tn.iit.stages.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

@Entity
public class Livrable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Le titre est obligatoire")
	private String titre;

	// accepter seulement un lien qui commence par http:// ou https://
	@NotBlank(message = "Le lien est obligatoire")
	@Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
	private String lien;

	@NotNull(message = "La date est obligatoire")
	private LocalDate dateDepot;

	@NotNull(message = "Le stage est obligatoire")
	@ManyToOne
	private Stage stage;

	public Livrable() {
	}

	public Livrable(String titre, String lien, LocalDate dateDepot, Stage stage) {
		this.titre = titre;
		this.lien = lien;
		this.dateDepot = dateDepot;
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public String getLien() {
		return lien;
	}

	public void setLien(String lien) {
		this.lien = lien;
	}

	public LocalDate getDateDepot() {
		return dateDepot;
	}

	public void setDateDepot(LocalDate dateDepot) {
		this.dateDepot = dateDepot;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
