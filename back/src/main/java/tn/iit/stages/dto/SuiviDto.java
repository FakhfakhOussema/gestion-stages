package tn.iit.stages.dto;

import java.util.List;

// Données d'un stage avec tout son suivi
public record SuiviDto(StageDto stage, List<EtapeDto> etapes, List<ReunionDto> reunions,
		List<ObservationDto> observations, List<AvancementDto> avancements, List<LivrableDto> livrables) {
}
