package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Livrable;
import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.Reunion;

public interface SuiviService {
    Reunion planifierReunion(Long stageId, Reunion reunion);
    Reunion modifierReunion(Long reunionId, Reunion reunion);
    Observation ajouterObservation(Long stageId, Observation observation);
    Etape declarerAvancement(Long etapeId, int pourcentage, String commentaire);
    Etape validerEtape(Long etapeId);
    Etape renvoyerEtape(Long etapeId);
    Livrable deposerLivrable(Long stageId, Livrable livrable);
    void supprimerLivrable(Long livrableId);
    List<Reunion> reunionsDuStage(Long stageId);
    List<Observation> observationsDuStage(Long stageId);
    List<Livrable> livrablesDuStage(Long stageId);
}
