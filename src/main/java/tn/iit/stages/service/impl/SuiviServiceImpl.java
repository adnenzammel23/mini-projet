package tn.iit.stages.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Livrable;
import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.Reunion;
import tn.iit.stages.domain.StatutEtape;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;

@Service
@Transactional
public class SuiviServiceImpl implements SuiviService {
    private final StageRepository stages;
    private final EtapeRepository etapes;
    private final ReunionRepository reunions;
    private final ObservationRepository observations;
    private final LivrableRepository livrables;

    public SuiviServiceImpl(StageRepository stages, EtapeRepository etapes, ReunionRepository reunions,
                            ObservationRepository observations, LivrableRepository livrables) {
        this.stages = stages; this.etapes = etapes; this.reunions = reunions;
        this.observations = observations; this.livrables = livrables;
    }

    @Override public Reunion planifierReunion(Long stageId, Reunion reunion) {
        var stage = stages.findById(stageId).orElseThrow(() -> new RessourceIntrouvable("Stage " + stageId + " introuvable"));
        stage.ajouterReunion(reunion);
        return reunion;
    }

    @Override public Reunion modifierReunion(Long reunionId, Reunion source) {
        Reunion cible = reunions.findById(reunionId).orElseThrow(() -> new RessourceIntrouvable("Réunion " + reunionId + " introuvable"));
        cible.setDateHeure(source.getDateHeure()); cible.setLieuOuLien(source.getLieuOuLien());
        cible.setCompteRendu(source.getCompteRendu()); cible.setStatut(source.getStatut());
        return cible;
    }

    @Override public Observation ajouterObservation(Long stageId, Observation observation) {
        var stage = stages.findById(stageId).orElseThrow(() -> new RessourceIntrouvable("Stage " + stageId + " introuvable"));
        if (observation.getDate() == null) observation.setDate(LocalDateTime.now());
        stage.ajouterObservation(observation);
        return observation;
    }

    @Override public Etape declarerAvancement(Long etapeId, int pourcentage, String commentaire) {
        if (pourcentage < 0 || pourcentage > 100) throw new RegleMetierViolee("Le pourcentage doit être compris entre 0 et 100");
        Etape etape = trouverEtape(etapeId);
        if (etape.getStatut() == StatutEtape.VALIDEE) throw new RegleMetierViolee("Une étape validée ne peut plus être modifiée");
        etape.setPourcentage(pourcentage);
        etape.setCommentaire(commentaire);
        etape.setStatut(pourcentage == 100 ? StatutEtape.SOUMISE : StatutEtape.EN_COURS);
        return etape;
    }

    @Override public Etape validerEtape(Long etapeId) {
        Etape etape = trouverEtape(etapeId);
        if (etape.getStatut() != StatutEtape.SOUMISE) throw new RegleMetierViolee("Seule une étape soumise peut être validée");
        etape.setStatut(StatutEtape.VALIDEE); etape.setPourcentage(100); etape.setDateValidation(LocalDateTime.now());
        return etape;
    }

    @Override public Etape renvoyerEtape(Long etapeId) {
        Etape etape = trouverEtape(etapeId);
        if (etape.getStatut() != StatutEtape.SOUMISE) throw new RegleMetierViolee("Seule une étape soumise peut être renvoyée");
        etape.setStatut(StatutEtape.EN_COURS); etape.setDateValidation(null);
        return etape;
    }

    @Override public Livrable deposerLivrable(Long stageId, Livrable livrable) {
        var stage = stages.findById(stageId).orElseThrow(() -> new RessourceIntrouvable("Stage " + stageId + " introuvable"));
        if (livrable.getDateDepot() == null) livrable.setDateDepot(LocalDateTime.now());
        stage.ajouterLivrable(livrable);
        return livrable;
    }

    @Override public void supprimerLivrable(Long livrableId) {
        if (!livrables.existsById(livrableId)) throw new RessourceIntrouvable("Livrable " + livrableId + " introuvable");
        livrables.deleteById(livrableId);
    }
    @Override @Transactional(readOnly = true) public List<Reunion> reunionsDuStage(Long stageId) { return reunions.findByStageIdOrderByDateHeure(stageId); }
    @Override @Transactional(readOnly = true) public List<Observation> observationsDuStage(Long stageId) { return observations.findByStageIdOrderByDateDesc(stageId); }
    @Override @Transactional(readOnly = true) public List<Livrable> livrablesDuStage(Long stageId) { return livrables.findByStageIdOrderByDateDepotDesc(stageId); }

    private Etape trouverEtape(Long id) {
        return etapes.findById(id).orElseThrow(() -> new RessourceIntrouvable("Étape " + id + " introuvable"));
    }
}
