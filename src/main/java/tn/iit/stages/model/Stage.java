package tn.iit.stages.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
public class Stage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Le sujet est obligatoire")
	private String sujet;

	@NotNull(message = "La date de début est obligatoire")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dateDebut;

	@NotNull(message = "La date de fin est obligatoire")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dateFin;

	@NotNull(message = "Le statut est obligatoire")
	@Enumerated(EnumType.STRING)
	private StatutStage statut = StatutStage.PREVU;

	// un étudiant a au plus un stage
	@NotNull(message = "L'étudiant est obligatoire")
	@OneToOne
	@JoinColumn(unique = true)
	private Etudiant etudiant;

	// l'encadrant peut être affecté plus tard
	@ManyToOne
	private Enseignant encadrant;

	@NotNull(message = "L'entreprise est obligatoire")
	@ManyToOne
	private Entreprise entreprise;

	public Stage() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public LocalDate getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(LocalDate dateDebut) {
		this.dateDebut = dateDebut;
	}

	public LocalDate getDateFin() {
		return dateFin;
	}

	public void setDateFin(LocalDate dateFin) {
		this.dateFin = dateFin;
	}

	public StatutStage getStatut() {
		return statut;
	}

	public void setStatut(StatutStage statut) {
		this.statut = statut;
	}

	public Etudiant getEtudiant() {
		return etudiant;
	}

	public void setEtudiant(Etudiant etudiant) {
		this.etudiant = etudiant;
	}

	public Enseignant getEncadrant() {
		return encadrant;
	}

	public void setEncadrant(Enseignant encadrant) {
		this.encadrant = encadrant;
	}

	public Entreprise getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(Entreprise entreprise) {
		this.entreprise = entreprise;
	}
}
