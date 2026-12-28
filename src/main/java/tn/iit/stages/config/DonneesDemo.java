package tn.iit.stages.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.model.Avancement;
import tn.iit.stages.model.Enseignant;
import tn.iit.stages.model.Entreprise;
import tn.iit.stages.model.Etudiant;
import tn.iit.stages.model.Livrable;
import tn.iit.stages.model.Observation;
import tn.iit.stages.model.Reunion;
import tn.iit.stages.model.Role;
import tn.iit.stages.model.Stage;
import tn.iit.stages.model.StatutStage;
import tn.iit.stages.model.TypeObservation;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.AvancementRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.SuiviService;

// Comptes et stages de démonstration, créés si app.demo=true (jamais pendant les tests)
@Component
@ConditionalOnProperty(name = "app.demo", havingValue = "true")
public class DonneesDemo implements CommandLineRunner {

	private final UtilisateurRepository utilisateurRepos;
	private final EtudiantRepository etudiantRepos;
	private final EnseignantRepository enseignantRepos;
	private final EntrepriseRepository entrepriseRepos;
	private final StageRepository stageRepos;
	private final ReunionRepository reunionRepos;
	private final ObservationRepository observationRepos;
	private final AvancementRepository avancementRepos;
	private final LivrableRepository livrableRepos;
	private final SuiviService suiviService;
	private final PasswordEncoder encoder;

	public DonneesDemo(UtilisateurRepository utilisateurRepos, EtudiantRepository etudiantRepos,
			EnseignantRepository enseignantRepos, EntrepriseRepository entrepriseRepos, StageRepository stageRepos,
			ReunionRepository reunionRepos, ObservationRepository observationRepos,
			AvancementRepository avancementRepos, LivrableRepository livrableRepos, SuiviService suiviService,
			PasswordEncoder encoder) {
		this.utilisateurRepos = utilisateurRepos;
		this.etudiantRepos = etudiantRepos;
		this.enseignantRepos = enseignantRepos;
		this.entrepriseRepos = entrepriseRepos;
		this.stageRepos = stageRepos;
		this.reunionRepos = reunionRepos;
		this.observationRepos = observationRepos;
		this.avancementRepos = avancementRepos;
		this.livrableRepos = livrableRepos;
		this.suiviService = suiviService;
		this.encoder = encoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		// ne rien ajouter si la base contient déjà des données
		if (etudiantRepos.count() > 0 || utilisateurRepos.existsByUsername("enseignant")) {
			return;
		}
		Enseignant enseignant = enseignantRepos.save(new Enseignant("Trabelsi", "Karim", "karim@example.com",
				"Génie logiciel", compte("enseignant", Role.ENSEIGNANT)));
		Etudiant sarra = etudiantRepos.save(new Etudiant("Ben Ali", "Sarra", "sarra@example.com", "GL3",
				compte("etudiant", Role.ETUDIANT)));
		Etudiant youssef = etudiantRepos.save(new Etudiant("Mansour", "Youssef", "youssef@example.com", "GL3",
				compte("etudiant2", Role.ETUDIANT)));
		Entreprise entreprise = entrepriseRepos
				.save(new Entreprise("Société Démo", "Sfax", "contact@example.com", "74000000"));

		LocalDate aujourdhui = LocalDate.now();
		Stage stage = creerStage("Application de gestion de stock", StatutStage.EN_COURS, aujourdhui.minusDays(30),
				sarra, enseignant, entreprise);
		creerStage("Site vitrine", StatutStage.PREVU, aujourdhui.plusDays(30), youssef, enseignant, entreprise);

		reunionRepos.save(new Reunion(aujourdhui.minusDays(25).atTime(10, 0), "Lancement du stage",
				"Objectifs validés", stage));
		observationRepos.save(new Observation(aujourdhui.minusDays(25), TypeObservation.OBSERVATION,
				"Bon démarrage", stage));
		avancementRepos.save(new Avancement(aujourdhui.minusDays(10), 30, "Diagrammes de classes terminés", stage));
		livrableRepos.save(new Livrable("Cahier des charges", "https://example.com/cahier.pdf",
				aujourdhui.minusDays(20), stage));
	}

	// le mot de passe de démonstration est le même que le login
	private Utilisateur compte(String login, Role role) {
		return new Utilisateur(login, encoder.encode(login), role);
	}

	private Stage creerStage(String sujet, StatutStage statut, LocalDate debut, Etudiant etudiant,
			Enseignant encadrant, Entreprise entreprise) {
		Stage stage = new Stage();
		stage.setSujet(sujet);
		stage.setStatut(statut);
		stage.setDateDebut(debut);
		stage.setDateFin(debut.plusMonths(3));
		stage.setEtudiant(etudiant);
		stage.setEncadrant(encadrant);
		stage.setEntreprise(entreprise);
		stageRepos.save(stage);
		suiviService.creerEtapesParDefaut(stage);
		return stage;
	}
}
