package tn.iit.stages.rest;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import tn.iit.stages.service.IntrouvableException;

// Transforme les erreurs de l'API en réponse JSON : { "message": "..." }
@RestControllerAdvice(basePackages = "tn.iit.stages.rest")
public class GestionErreursApi {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> donneeInvalide(MethodArgumentNotValidException e) {
		return Map.of("message", e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
	}

	// JSON illisible, date ou type inconnu
	@ExceptionHandler(HttpMessageNotReadableException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> requeteIllisible() {
		return Map.of("message", "Les données envoyées ne sont pas valides");
	}

	@ExceptionHandler(AccessDeniedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public Map<String, String> accesInterdit(AccessDeniedException e) {
		return Map.of("message", e.getMessage());
	}

	@ExceptionHandler(IntrouvableException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Map<String, String> introuvable(IntrouvableException e) {
		return Map.of("message", e.getMessage());
	}
}
