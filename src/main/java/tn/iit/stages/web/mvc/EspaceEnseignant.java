package tn.iit.stages.web.mvc;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Livrable;
import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.Reunion;
import tn.iit.stages.domain.Role;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutEtape;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.service.UtilisateurService;
import tn.iit.stages.service.exception.AccesRefuse;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.mvc.form.ObservationForm;
import tn.iit.stages.web.mvc.form.ReunionForm;

/**
 * Espace enseignant. SuiviService ne vérifie pas l'encadrant : chaque méthode vérifie ici que le stage
 * est bien suivi par l'enseignant connecté, et que l'étape ou la réunion appartient à ce stage.
 */
@Component
@Transactional
public class EspaceEnseignant {
    private final UtilisateurService utilisateurs;
    private final StageService stages;
    private final SuiviService suivi;

    public EspaceEnseignant(UtilisateurService utilisateurs, StageService stages, SuiviService suivi) {
        this.utilisateurs = utilisateurs;
        this.stages = stages;
        this.suivi = suivi;
    }

    public record VueEtape(Long id, String titre, int pourcentage, String commentaire, StatutEtape statut,
                           LocalDateTime dateValidation) { }

    public record Dossier(VueStage stage, List<VueEtape> etapes, List<Reunion> reunions,
                          List<Observation> observations, List<Livrable> livrables) { }

    @Transactional(readOnly = true)
    public List<VueStage> mesStages(String email) {
        return stages.stagesDeLEncadrant(enseignantId(email)).stream().map(VueStage::de).toList();
    }

    @Transactional(readOnly = true)
    public Dossier dossier(Long stageId, String email) {
        Stage stage = monStage(stageId, email);
        List<VueEtape> etapes = stage.getEtapes().stream()
                .map(e -> new VueEtape(e.getId(), e.getTitre(), e.getPourcentage(), e.getCommentaire(),
                        e.getStatut(), e.getDateValidation()))
                .toList();
        return new Dossier(VueStage.de(stage), etapes, suivi.reunionsDuStage(stageId),
                suivi.observationsDuStage(stageId), suivi.livrablesDuStage(stageId));
    }

    public void validerEtape(Long stageId, Long etapeId, String email) {
        verifierEtape(stageId, etapeId, email);
        suivi.validerEtape(etapeId);
    }

    public void renvoyerEtape(Long stageId, Long etapeId, String email) {
        verifierEtape(stageId, etapeId, email);
        suivi.renvoyerEtape(etapeId);
    }

    public void ajouterObservation(Long stageId, ObservationForm form, String email) {
        monStage(stageId, email);
        suivi.ajouterObservation(stageId, new Observation(form.getType(), form.getContenu().trim(), null));
    }

    public void ajouterReunion(Long stageId, ReunionForm form, String email) {
        monStage(stageId, email);
        suivi.planifierReunion(stageId, form.versEntite());
    }

    @Transactional(readOnly = true)
    public Reunion reunion(Long stageId, Long reunionId, String email) {
        monStage(stageId, email);
        return suivi.reunionsDuStage(stageId).stream()
                .filter(r -> r.getId().equals(reunionId)).findFirst()
                .orElseThrow(() -> new AccesRefuse("Cette réunion ne fait pas partie de ce stage"));
    }

    public void modifierReunion(Long stageId, Long reunionId, ReunionForm form, String email) {
        reunion(stageId, reunionId, email);
        suivi.modifierReunion(reunionId, form.versEntite());
    }

    private void verifierEtape(Long stageId, Long etapeId, String email) {
        boolean duStage = monStage(stageId, email).getEtapes().stream().map(Etape::getId).anyMatch(etapeId::equals);
        if (!duStage) throw new AccesRefuse("Cette étape ne fait pas partie de ce stage");
    }

    private Stage monStage(Long stageId, String email) {
        Long enseignantId = enseignantId(email);
        Stage stage = stages.trouver(stageId).orElseThrow(() -> new RessourceIntrouvable("Stage introuvable"));
        if (stage.getEncadrant() == null || !stage.getEncadrant().getId().equals(enseignantId)) {
            throw new AccesRefuse("Vous n'encadrez pas ce stage");
        }
        return stage;
    }

    private Long enseignantId(String email) {
        return utilisateurs.trouverParEmail(email)
                .filter(u -> u.getRole() == Role.ENSEIGNANT)
                .orElseThrow(() -> new AccesRefuse("Espace réservé aux enseignants"))
                .getId();
    }
}
