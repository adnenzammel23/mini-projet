package tn.iit.stages.web.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvancementRequete(
        @NotNull(message = "Le pourcentage est obligatoire")
        @Min(value = 0, message = "Le pourcentage doit être compris entre 0 et 100")
        @Max(value = 100, message = "Le pourcentage doit être compris entre 0 et 100")
        Integer pourcentage,
        @Size(max = 2000, message = "Le commentaire ne doit pas dépasser 2000 caractères")
        String commentaire) { }
