package tn.iit.stages.web.mvc;

import java.time.LocalDate;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;

/**
 * Ce qu'une page affiche d'un stage. Construit à l'intérieur d'une transaction, car les relations
 * de Stage sont LAZY et open-in-view est désactivé.
 */
public record VueStage(Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, StatutStage statut,
                       Long etudiantId, String etudiant, Long entrepriseId, String entreprise,
                       Long encadrantId, String encadrant) {

    public static VueStage de(Stage s) {
        var etudiant = s.getEtudiant();
        var encadrant = s.getEncadrant();
        return new VueStage(s.getId(), s.getSujet(), s.getDateDebut(), s.getDateFin(), s.getStatut(),
                etudiant.getId(), etudiant.getPrenom() + " " + etudiant.getNom(),
                s.getEntreprise().getId(), s.getEntreprise().getRaisonSociale(),
                encadrant == null ? null : encadrant.getId(),
                encadrant == null ? null : encadrant.getPrenom() + " " + encadrant.getNom());
    }
}
