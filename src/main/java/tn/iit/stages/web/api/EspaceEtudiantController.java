package tn.iit.stages.web.api;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.web.api.dto.AvancementRequete;
import tn.iit.stages.web.api.dto.EtapeDto;
import tn.iit.stages.web.api.dto.LivrableDto;
import tn.iit.stages.web.api.dto.LivrableRequete;
import tn.iit.stages.web.api.dto.MonStageDto;
import tn.iit.stages.web.api.dto.ObservationDto;
import tn.iit.stages.web.api.dto.ReunionDto;

/** Endpoints de l’étudiant stagiaire (rôle ETUDIANT). */
@RestController
@RequestMapping("/api")
public class EspaceEtudiantController {
    private final EspaceEtudiant espace;

    public EspaceEtudiantController(EspaceEtudiant espace) { this.espace = espace; }

    @GetMapping("/mon-stage")
    public MonStageDto monStage(Principal principal) { return espace.monStage(principal.getName()); }

    @PatchMapping("/etapes/{id}/avancement")
    public EtapeDto declarerAvancement(Principal principal, @PathVariable Long id,
                                       @Valid @RequestBody AvancementRequete requete) {
        return espace.declarerAvancement(principal.getName(), id, requete);
    }

    @GetMapping("/mon-stage/livrables")
    public List<LivrableDto> livrables(Principal principal) { return espace.livrables(principal.getName()); }

    @PostMapping("/mon-stage/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDto deposerLivrable(Principal principal, @Valid @RequestBody LivrableRequete requete) {
        return espace.deposerLivrable(principal.getName(), requete);
    }

    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivrable(Principal principal, @PathVariable Long id) {
        espace.supprimerLivrable(principal.getName(), id);
    }

    @GetMapping("/mon-stage/observations")
    public List<ObservationDto> observations(Principal principal) { return espace.observations(principal.getName()); }

    @GetMapping("/mon-stage/reunions")
    public List<ReunionDto> reunions(Principal principal) { return espace.reunions(principal.getName()); }
}
