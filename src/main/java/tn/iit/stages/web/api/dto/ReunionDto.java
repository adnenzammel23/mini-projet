package tn.iit.stages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.stages.domain.StatutReunion;

public record ReunionDto(Long id, LocalDateTime dateHeure, String lieuOuLien, String compteRendu,
                         StatutReunion statut) { }
