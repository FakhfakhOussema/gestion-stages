package tn.iit.stages.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import tn.iit.stages.model.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;

// Spring Security appelle ce service pour chercher le compte pendant la connexion
@Service
public class UtilisateurDetailsService implements UserDetailsService {

	private final UtilisateurRepository utilisateurRepos;

	public UtilisateurDetailsService(UtilisateurRepository utilisateurRepos) {
		this.utilisateurRepos = utilisateurRepos;
	}

	@Override
	public UserDetails loadUserByUsername(String username) {
		Utilisateur u = utilisateurRepos.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Compte introuvable"));
		return User.withUsername(u.getUsername())
				.password(u.getPassword())
				.roles(u.getRole().name())
				.build();
	}
}
