package tn.iit.stages.service;

// Exception levée quand une règle de gestion n'est pas respectée
public class GestionException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public GestionException(String message) {
		super(message);
	}
}
