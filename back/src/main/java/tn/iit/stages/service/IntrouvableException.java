package tn.iit.stages.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Exception levée quand un élément n'existe pas dans la base (code 404)
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IntrouvableException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public IntrouvableException(String message) {
		super(message);
	}
}
