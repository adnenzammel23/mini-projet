package tn.iit.stages.web.mvc;

import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import tn.iit.stages.service.UtilisateurService;

/** Ajoute {@code compte} au modèle de toutes les pages de web.mvc, pour le menu. */
@ControllerAdvice(basePackages = "tn.iit.stages.web.mvc")
public class CompteConnecteAdvice {
    private final UtilisateurService utilisateurs;

    public CompteConnecteAdvice(UtilisateurService utilisateurs) { this.utilisateurs = utilisateurs; }

    @ModelAttribute("compte")
    public CompteConnecte compte(Principal principal) {
        if (principal == null) return null;
        return utilisateurs.trouverParEmail(principal.getName())
                .map(u -> new CompteConnecte(u.getPrenom() + " " + u.getNom(), u.getRole().name()))
                .orElse(null);
    }
}
