package tn.iit.stages.web.api.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.domain.Entreprise;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Livrable;
import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.Reunion;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.Utilisateur;
import tn.iit.stages.service.StatistiqueService.StatistiquesStages;
import tn.iit.stages.web.api.dto.EncadrantDto;
import tn.iit.stages.web.api.dto.EntrepriseDto;
import tn.iit.stages.web.api.dto.EtapeDto;
import tn.iit.stages.web.api.dto.LivrableDto;
import tn.iit.stages.web.api.dto.MonStageDto;
import tn.iit.stages.web.api.dto.ObservationDto;
import tn.iit.stages.web.api.dto.ReunionDto;
import tn.iit.stages.web.api.dto.StageResumeDto;
import tn.iit.stages.web.api.dto.StatistiquesDto;
import tn.iit.stages.web.api.dto.UtilisateurDto;

/** Convertit les entités en DTO : une entité JPA ne sort jamais dans le JSON. */
@Component
public class ApiMapper {

    public UtilisateurDto versDto(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getRole());
    }

    /** À appeler dans une transaction : les étapes sont chargées à la demande (LAZY). */
    public MonStageDto versMonStage(Stage s) {
        return new MonStageDto(s.getId(), s.getSujet(), s.getDateDebut(), s.getDateFin(), s.getStatut(),
                versDto(s.getEntreprise()), versDto(s.getEncadrant()),
                s.getEtapes().stream().map(this::versDto).toList());
    }

    public StageResumeDto versResume(Stage s) {
        return new StageResumeDto(s.getId(), s.getSujet(), nomComplet(s.getEtudiant()),
                s.getEntreprise().getRaisonSociale(), nomComplet(s.getEncadrant()),
                s.getDateDebut(), s.getDateFin(), s.getStatut());
    }

    public EtapeDto versDto(Etape e) {
        return new EtapeDto(e.getId(), e.getOrdre(), e.getTitre(), e.getPourcentage(), e.getCommentaire(),
                e.getStatut(), e.getDateValidation());
    }

    public LivrableDto versDto(Livrable l) {
        return new LivrableDto(l.getId(), l.getTitre(), l.getUrl(), l.getDateDepot());
    }

    public ObservationDto versDto(Observation o) {
        return new ObservationDto(o.getId(), o.getType(), o.getContenu(), o.getDate());
    }

    public ReunionDto versDto(Reunion r) {
        return new ReunionDto(r.getId(), r.getDateHeure(), r.getLieuOuLien(), r.getCompteRendu(), r.getStatut());
    }

    public StatistiquesDto versDto(StatistiquesStages s) {
        long total = s.parStatut().values().stream().mapToLong(Long::longValue).sum();
        return new StatistiquesDto(total, s.parStatut(), s.parEntreprise(), s.parEnseignant());
    }

    private EntrepriseDto versDto(Entreprise e) {
        return new EntrepriseDto(e.getRaisonSociale(), e.getSecteur(), e.getAdresse(), e.getEmailContact());
    }

    private EncadrantDto versDto(Enseignant e) {
        return e == null ? null
                : new EncadrantDto(e.getNom(), e.getPrenom(), e.getEmail(), e.getDepartement(), e.getSpecialite());
    }

    private String nomComplet(Utilisateur u) { return u == null ? null : u.getPrenom() + " " + u.getNom(); }
}
