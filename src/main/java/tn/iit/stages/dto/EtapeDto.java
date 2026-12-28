package tn.iit.stages.dto;

import java.time.LocalDate;

import tn.iit.stages.model.Etape;

public record EtapeDto(Long id, int ordre, String intitule, boolean validee, LocalDate dateValidation) {

	public static EtapeDto de(Etape e) {
		return new EtapeDto(e.getId(), e.getOrdre(), e.getIntitule(), e.isValidee(), e.getDateValidation());
	}
}
