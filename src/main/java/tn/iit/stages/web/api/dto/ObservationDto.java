package tn.iit.stages.web.api.dto;

import java.time.LocalDateTime;
import tn.iit.stages.domain.TypeObservation;

public record ObservationDto(Long id, TypeObservation type, String contenu, LocalDateTime date) { }
