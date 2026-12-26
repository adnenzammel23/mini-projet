package tn.iit.stages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.stages.domain.StatutEtape;

public record EtapeDto(Long id, int ordre, String titre, int pourcentage, String commentaire,
                       StatutEtape statut, LocalDateTime dateValidation) { }
