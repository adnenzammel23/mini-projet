package tn.iit.stages.web.mvc;

/** Ce que l'en-tête des pages a besoin de savoir sur l'utilisateur (sans le mot de passe). */
public record CompteConnecte(String nomComplet, String role) { }
