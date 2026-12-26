package tn.iit.stages.service;

import java.util.Optional;
import tn.iit.stages.domain.Utilisateur;

/** Retrouve le compte connecté à partir de son email (identifiant Spring Security). */
public interface UtilisateurService {
    Optional<Utilisateur> trouverParEmail(String email);
}
