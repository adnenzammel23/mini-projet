package tn.iit.stages.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StatistiqueService;

@Service
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {
    private final StageRepository stages;
    public StatistiqueServiceImpl(StageRepository stages) { this.stages = stages; }

    @Override public StatistiquesStages calculer() {
        Map<String, Long> parStatut = new LinkedHashMap<>();
        for (StatutStage statut : StatutStage.values()) parStatut.put(statut.name(), stages.countByStatut(statut));
        Map<String, Long> parEntreprise = new LinkedHashMap<>();
        Map<String, Long> parEnseignant = new LinkedHashMap<>();
        for (Stage stage : stages.findAllByOrderByDateDebutDesc()) {
            parEntreprise.merge(stage.getEntreprise().getRaisonSociale(), 1L, Long::sum);
            if (stage.getEncadrant() != null) {
                String nom = stage.getEncadrant().getPrenom() + " " + stage.getEncadrant().getNom();
                parEnseignant.merge(nom, 1L, Long::sum);
            }
        }
        return new StatistiquesStages(Map.copyOf(parStatut), Map.copyOf(parEntreprise), Map.copyOf(parEnseignant));
    }
}
