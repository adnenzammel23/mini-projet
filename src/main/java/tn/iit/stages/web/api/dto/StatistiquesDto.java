package tn.iit.stages.web.api.dto;

import java.util.Map;

public record StatistiquesDto(long total, Map<String, Long> parStatut, Map<String, Long> parEntreprise,
                              Map<String, Long> parEnseignant) { }
