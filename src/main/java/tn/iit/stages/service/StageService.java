package tn.iit.stages.service;

import java.util.List;
import java.util.Optional;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;

public interface StageService {
    List<Stage> lister(StatutStage statut);
    Optional<Stage> trouver(Long id);
    Stage creer(Stage stage);
    Stage modifier(Long id, Stage stage);
    Stage affecterEncadrant(Long stageId, Long enseignantId);
    List<Stage> stagesDeLEncadrant(Long enseignantId);
    List<Stage> stagesDeLEtudiant(Long etudiantId);
    Optional<Stage> stageDeLEtudiant(Etudiant etudiant);
}
