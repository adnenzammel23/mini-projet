package tn.iit.stages.web.mvc;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import tn.iit.stages.service.exception.AccesRefuse;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;

/** Erreurs des pages HTML. Limité à web.mvc : l'API garde ses réponses JSON. */
@ControllerAdvice(basePackages = "tn.iit.stages.web.mvc")
public class ErreursMvcAdvice {

    @ExceptionHandler(RessourceIntrouvable.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable() { return "error/404"; }

    @ExceptionHandler(AccesRefuse.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuse() { return "error/403"; }

    /** Filet de sécurité : les contrôleurs traitent déjà les cas prévus. */
    @ExceptionHandler(RegleMetierViolee.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String regle(RegleMetierViolee e, Model modele) {
        modele.addAttribute("erreur", e.getMessage());
        return "erreur-metier";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String donneesEnConflit(Model modele) {
        modele.addAttribute("erreur", "Opération impossible : ces données sont en double ou encore utilisées.");
        return "erreur-metier";
    }
}
