package tn.iit.stages.service;

import java.util.Map;

public interface StatistiqueService {
    StatistiquesStages calculer();

    record StatistiquesStages(Map<String, Long> parStatut,
                              Map<String, Long> parEntreprise,
                              Map<String, Long> parEnseignant) { }
}
