package tn.iit.stages.dto;

import tn.iit.stages.model.Role;

// Nom et rôle de l'utilisateur connecté
public record CompteDto(String login, String nom, Role role) {
}
