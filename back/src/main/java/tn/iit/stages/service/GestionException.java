package tn.iit.stages.service;

// Règle de gestion non respectée : le message est affiché à l'administrateur
public class GestionException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public GestionException(String message) {
		super(message);
	}
}
