package tn.iit.stages.web.mvc;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.mvc.form.StageForm;

/** Prépare les stages pour les pages d'administration et convertit le formulaire en entité. */
@Component
public class GestionStages {
    private final StageService stages;
    private final EtudiantService etudiants;
    private final EntrepriseService entreprises;

    public GestionStages(StageService stages, EtudiantService etudiants, EntrepriseService entreprises) {
        this.stages = stages;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
    }

    @Transactional(readOnly = true)
    public List<VueStage> lister(StatutStage statut) {
        return stages.lister(statut).stream().map(VueStage::de).toList();
    }

    @Transactional(readOnly = true)
    public VueStage trouver(Long id) {
        return stages.trouver(id).map(VueStage::de)
                .orElseThrow(() -> new RessourceIntrouvable("Stage introuvable"));
    }

    public void creer(StageForm form) { stages.creer(versEntite(form)); }

    public void modifier(Long id, StageForm form) { stages.modifier(id, versEntite(form)); }

    private Stage versEntite(StageForm form) {
        var etudiant = etudiants.trouver(form.getEtudiantId())
                .orElseThrow(() -> new RessourceIntrouvable("Étudiant introuvable"));
        var entreprise = entreprises.trouver(form.getEntrepriseId())
                .orElseThrow(() -> new RessourceIntrouvable("Entreprise introuvable"));
        Stage stage = new Stage(form.getSujet().trim(), form.getDateDebut(), form.getDateFin(), etudiant, entreprise);
        stage.setStatut(form.getStatut());
        return stage;
    }
}
