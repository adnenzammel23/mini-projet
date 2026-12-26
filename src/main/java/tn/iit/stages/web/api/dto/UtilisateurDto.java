package tn.iit.stages.web.api.dto;

import tn.iit.stages.domain.Role;

public record UtilisateurDto(Long id, String nom, String prenom, String email, Role role) { }
