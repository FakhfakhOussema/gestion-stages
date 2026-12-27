package tn.iit.stages.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.iit.stages.model.Role;
import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;

// Crée le premier compte administrateur au démarrage
@Component
public class AdminInit implements CommandLineRunner {

	private final UtilisateurRepository utilisateurRepos;
	private final PasswordEncoder encoder;
	private final String motDePasse;

	public AdminInit(UtilisateurRepository utilisateurRepos, PasswordEncoder encoder,
			@Value("${ADMIN_PASSWORD:admin}") String motDePasse) {
		this.utilisateurRepos = utilisateurRepos;
		this.encoder = encoder;
		this.motDePasse = motDePasse;
	}

	@Override
	public void run(String... args) {
		if (!utilisateurRepos.existsByUsername("admin")) {
			utilisateurRepos.save(new Utilisateur("admin", encoder.encode(motDePasse), Role.ADMIN));
		}
	}
}
