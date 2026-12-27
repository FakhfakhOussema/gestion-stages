package tn.iit.stages.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tn.iit.stages.model.Role;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;

// Comptes de connexion des étudiants et des enseignants
@Service
public class CompteService {

	private final UtilisateurRepository utilisateurRepos;
	private final PasswordEncoder encoder;

	public CompteService(UtilisateurRepository utilisateurRepos, PasswordEncoder encoder) {
		this.utilisateurRepos = utilisateurRepos;
		this.encoder = encoder;
	}

	public Utilisateur creer(String username, String password, Role role) {
		if (username.isBlank() || password.isBlank())
			throw new GestionException("Le login et le mot de passe sont obligatoires");
		verifierLoginLibre(username);
		return new Utilisateur(username, encoder.encode(password), role);
	}

	// un mot de passe vide signifie : garder l'ancien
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

	private void verifierLoginLibre(String username) {
		if (utilisateurRepos.existsByUsername(username))
			throw new GestionException("Ce login est déjà utilisé");
	}
}
