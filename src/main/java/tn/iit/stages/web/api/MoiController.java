package tn.iit.stages.web.api;

import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.service.UtilisateurService;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.api.dto.UtilisateurDto;
import tn.iit.stages.web.api.mapper.ApiMapper;

/** Compte connecté : permet à la CSR de connaître le rôle et d’afficher le bon espace. */
@RestController
public class MoiController {
    private final UtilisateurService utilisateurs;
    private final ApiMapper mapper;

    public MoiController(UtilisateurService utilisateurs, ApiMapper mapper) {
        this.utilisateurs = utilisateurs;
        this.mapper = mapper;
    }

    @GetMapping("/api/moi")
    public UtilisateurDto moi(Principal principal) {
        return utilisateurs.trouverParEmail(principal.getName()).map(mapper::versDto)
                .orElseThrow(() -> new RessourceIntrouvable("Compte introuvable"));
    }
}
