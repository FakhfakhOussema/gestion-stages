package tn.iit.stages.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Élément absent de la base : la réponse a le code 404
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IntrouvableException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public IntrouvableException(String message) {
		super(message);
	}
}
