package tn.iit.stages.web.api.dto;

import java.time.LocalDate;
import tn.iit.stages.domain.StatutStage;

/** Ligne de la liste des stages consultée par l’administrateur. */
public record StageResumeDto(Long id, String sujet, String etudiant, String entreprise, String encadrant,
                             LocalDate dateDebut, LocalDate dateFin, StatutStage statut) { }
