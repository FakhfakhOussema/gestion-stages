package tn.iit.stages.dto;

import java.time.LocalDate;

import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;

public record StageDto(Long id, String sujet, StatutStage statut, LocalDate dateDebut, LocalDate dateFin,
		String etudiant, String classe, String entreprise, String encadrant) {

	public static StageDto de(Stage s) {
		Etudiant et = s.getEtudiant();
		Enseignant en = s.getEncadrant();
		return new StageDto(s.getId(), s.getSujet(), s.getStatut(), s.getDateDebut(), s.getDateFin(),
				et.getPrenom() + " " + et.getNom(), et.getClasse(), s.getEntreprise().getRaisonSociale(),
				en == null ? null : en.getPrenom() + " " + en.getNom());
	}
}
