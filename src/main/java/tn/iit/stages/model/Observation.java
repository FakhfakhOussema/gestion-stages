package tn.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
public class Observation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "La date est obligatoire")
	private LocalDate date;

	@NotNull(message = "Le type est obligatoire")
	@Enumerated(EnumType.STRING)
	private TypeObservation type;

	@NotBlank(message = "Le contenu est obligatoire")
	@Column(length = 1000)
	private String contenu;

	@NotNull(message = "Le stage est obligatoire")
	@ManyToOne
	private Stage stage;

	public Observation() {
	}

	public Observation(LocalDate date, TypeObservation type, String contenu, Stage stage) {
		this.date = date;
		this.type = type;
		this.contenu = contenu;
		this.stage = stage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public TypeObservation getType() {
		return type;
	}

	public void setType(TypeObservation type) {
		this.type = type;
	}

	public String getContenu() {
		return contenu;
	}

	public void setContenu(String contenu) {
		this.contenu = contenu;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
