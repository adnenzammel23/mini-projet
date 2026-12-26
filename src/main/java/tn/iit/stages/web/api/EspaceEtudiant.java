package tn.iit.stages.web.api;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.domain.Livrable;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.service.UtilisateurService;
import tn.iit.stages.service.exception.AccesRefuse;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.api.dto.AvancementRequete;
import tn.iit.stages.web.api.dto.EtapeDto;
import tn.iit.stages.web.api.dto.LivrableDto;
import tn.iit.stages.web.api.dto.LivrableRequete;
import tn.iit.stages.web.api.dto.MonStageDto;
import tn.iit.stages.web.api.dto.ObservationDto;
import tn.iit.stages.web.api.dto.ReunionDto;
import tn.iit.stages.web.api.mapper.ApiMapper;

/**
 * Relie l’étudiant connecté à son stage, puis délègue aux services métier.
 * Garantit qu’un étudiant n’agit que sur les étapes et livrables de son propre stage.
 */
@Component
public class EspaceEtudiant {
    private final UtilisateurService utilisateurs;
    private final EtudiantService etudiants;
    private final StageService stages;
    private final SuiviService suivi;
    private final ApiMapper mapper;

    public EspaceEtudiant(UtilisateurService utilisateurs, EtudiantService etudiants, StageService stages,
                          SuiviService suivi, ApiMapper mapper) {
        this.utilisateurs = utilisateurs;
        this.etudiants = etudiants;
        this.stages = stages;
        this.suivi = suivi;
        this.mapper = mapper;
    }

    /** Transaction nécessaire : les étapes du stage sont LAZY et open-in-view est désactivé. */
    @Transactional(readOnly = true)
    public MonStageDto monStage(String email) { return mapper.versMonStage(stageDe(email)); }

    @Transactional
    public EtapeDto declarerAvancement(String email, Long etapeId, AvancementRequete requete) {
        boolean sienne = stageDe(email).getEtapes().stream().anyMatch(e -> e.getId().equals(etapeId));
        if (!sienne) throw new AccesRefuse("Cette étape ne fait pas partie de votre stage");
        return mapper.versDto(suivi.declarerAvancement(etapeId, requete.pourcentage(), requete.commentaire()));
    }

    public List<LivrableDto> livrables(String email) {
        return suivi.livrablesDuStage(stageDe(email).getId()).stream().map(mapper::versDto).toList();
    }

    /** Pas de transaction englobante : l’identifiant du livrable est généré à la validation de celle du service. */
    public LivrableDto deposerLivrable(String email, LivrableRequete requete) {
        Livrable livrable = new Livrable(requete.titre().trim(), requete.url().trim(), null);
        return mapper.versDto(suivi.deposerLivrable(stageDe(email).getId(), livrable));
    }

    public void supprimerLivrable(String email, Long livrableId) {
        boolean sien = suivi.livrablesDuStage(stageDe(email).getId()).stream()
                .anyMatch(l -> l.getId().equals(livrableId));
        if (!sien) throw new AccesRefuse("Ce livrable ne fait pas partie de votre stage");
        suivi.supprimerLivrable(livrableId);
    }

    public List<ObservationDto> observations(String email) {
        return suivi.observationsDuStage(stageDe(email).getId()).stream().map(mapper::versDto).toList();
    }

    public List<ReunionDto> reunions(String email) {
        return suivi.reunionsDuStage(stageDe(email).getId()).stream().map(mapper::versDto).toList();
    }

    /** Stage en cours ou planifié ; à défaut, le plus récent stage terminé pour qu’il reste consultable. */
    private Stage stageDe(String email) {
        Etudiant etudiant = utilisateurs.trouverParEmail(email)
                .flatMap(u -> etudiants.trouver(u.getId()))
                .orElseThrow(() -> new AccesRefuse("Espace réservé aux étudiants"));
        return stages.stageDeLEtudiant(etudiant)
                .or(() -> stages.stagesDeLEtudiant(etudiant.getId()).stream()
                        .filter(s -> s.getStatut() == StatutStage.TERMINE).findFirst())
                .orElseThrow(() -> new RessourceIntrouvable("Aucun stage ne vous est encore attribué"));
    }
}
