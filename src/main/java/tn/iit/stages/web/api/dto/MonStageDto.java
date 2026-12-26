package tn.iit.stages.web.api.dto;

import java.time.LocalDate;
import java.util.List;
import tn.iit.stages.domain.StatutStage;

/** Stage de l’étudiant connecté. {@code encadrant} est nul tant qu’aucun enseignant n’est affecté. */
public record MonStageDto(Long id, String sujet, LocalDate dateDebut, LocalDate dateFin, StatutStage statut,
                          EntrepriseDto entreprise, EncadrantDto encadrant, List<EtapeDto> etapes) { }
