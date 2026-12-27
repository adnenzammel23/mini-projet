package tn.iit.stages.web.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Page de connexion et aiguillage vers l'espace du rôle. */
@Controller
public class AccueilController {

    @GetMapping("/login")
    public String connexion(Authentication authentification) {
        return authentification == null ? "login" : "redirect:/";
    }

    @GetMapping("/")
    public String accueil(Authentication authentification) {
        if (authentification == null) return "redirect:/login";
        if (aLeRole(authentification, "ADMIN")) return "redirect:/admin/stages";
        if (aLeRole(authentification, "ENSEIGNANT")) return "redirect:/enseignant/etudiants";
        return "redirect:/app/";
    }

    private boolean aLeRole(Authentication authentification, String role) {
        return authentification.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
