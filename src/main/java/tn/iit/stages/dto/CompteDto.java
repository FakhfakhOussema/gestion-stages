package tn.iit.stages.dto;

import tn.iit.stages.model.Role;

// L'utilisateur connecté, affiché dans la barre du haut
public record CompteDto(String login, String nom, Role role) {
}
