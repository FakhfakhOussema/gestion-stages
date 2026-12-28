package tn.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
public class Avancement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "La date est obligatoire")
	private LocalDate date;

	@Min(value = 0, message = "Le pourcentage est entre 0 et 100")
	@Max(value = 100, message = "Le pourcentage est entre 0 et 100")
	private int pourcentage;

	@NotBlank(message = "La description est obligatoire")
	@Column(length = 1000)
	private String description;

	@NotNull(message = "Le stage est obligatoire")
	@ManyToOne
	private Stage stage;

	public Avancement() {
	}

	public Avancement(LocalDate date, int pourcentage, String description, Stage stage) {
		this.date = date;
		this.pourcentage = pourcentage;
		this.description = description;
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

	public int getPourcentage() {
		return pourcentage;
	}

	public void setPourcentage(int pourcentage) {
		this.pourcentage = pourcentage;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}
}
