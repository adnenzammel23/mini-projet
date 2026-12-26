package tn.iit.stages.web.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LivrableRequete(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 180, message = "Le titre ne doit pas dépasser 180 caractères")
        String titre,
        @NotBlank(message = "Le lien est obligatoire")
        @Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
        @Size(max = 1000, message = "Le lien ne doit pas dépasser 1000 caractères")
        String url) { }
