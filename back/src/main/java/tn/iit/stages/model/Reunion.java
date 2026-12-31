package tn.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
public class Reunion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "La date est obligatoire")
	private LocalDateTime dateHeure;

	@NotBlank(message = "Le sujet est obligatoire")
	private String sujet;

	// compte rendu facultatif
	@Column(length = 1000)
	private String compteRendu;

	@NotNull(message = "Le stage est obligatoire")
	@ManyToOne
	private Stage stage;

	public Reunion() {
	}

	public Reunion(LocalDateTime dateHeure, String sujet, String compteRendu, Stage stage) {
		this.dateHeure = dateHeure;
		this.sujet = sujet;
		this.compteRendu = compteRendu;
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getDateHeure() {
		return dateHeure;
	}

	public void setDateHeure(LocalDateTime dateHeure) {
		this.dateHeure = dateHeure;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public String getCompteRendu() {
		return compteRendu;
	}

	public void setCompteRendu(String compteRendu) {
		this.compteRendu = compteRendu;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
