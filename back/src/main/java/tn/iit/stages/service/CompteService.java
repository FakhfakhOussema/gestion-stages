package tn.iit.stages.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tn.iit.stages.dto.CompteDto;
import tn.iit.stages.model.Role;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.UtilisateurRepository;

// Gérer les comptes de connexion
@Service
public class CompteService {

	private final UtilisateurRepository utilisateurRepos;
	private final EtudiantRepository etudiantRepos;
	private final EnseignantRepository enseignantRepos;
	private final PasswordEncoder encoder;

	public CompteService(UtilisateurRepository utilisateurRepos, EtudiantRepository etudiantRepos,
			EnseignantRepository enseignantRepos, PasswordEncoder encoder) {
		this.utilisateurRepos = utilisateurRepos;
		this.etudiantRepos = etudiantRepos;
		this.enseignantRepos = enseignantRepos;
		this.encoder = encoder;
	}

	public Utilisateur creer(String username, String password, Role role) {
		if (username.isBlank() || password.isBlank())
			throw new GestionException("Le login et le mot de passe sont obligatoires");
		verifierLoginLibre(username);
		return new Utilisateur(username, encoder.encode(password), role);
	}

	// modifier le compte et garder l'ancien mot de passe si le nouveau est vide
	public void modifier(Utilisateur compte, String username, String password) {
		if (username.isBlank())
			throw new GestionException("Le login est obligatoire");
		if (!username.equals(compte.getUsername())) {
			verifierLoginLibre(username);
			compte.setUsername(username);
		}
		if (!password.isBlank())
			compte.setPassword(encoder.encode(password));
	}

	// retourner le nom et le rôle de l'utilisateur connecté
	public CompteDto connecte(String login) {
		Role role = utilisateurRepos.findByUsername(login)
				.orElseThrow(() -> new IntrouvableException("Compte introuvable")).getRole();
		String nom = switch (role) {
			case ETUDIANT -> etudiantRepos.findByUtilisateurUsername(login)
					.map(e -> e.getPrenom() + " " + e.getNom()).orElse(login);
			case ENSEIGNANT -> enseignantRepos.findByUtilisateurUsername(login)
					.map(e -> e.getPrenom() + " " + e.getNom()).orElse(login);
			case ADMIN -> login;
		};
		return new CompteDto(login, nom, role);
	}

	private void verifierLoginLibre(String username) {
		if (utilisateurRepos.existsByUsername(username))
			throw new GestionException("Ce login est déjà utilisé");
	}
}
