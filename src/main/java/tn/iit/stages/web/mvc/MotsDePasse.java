package tn.iit.stages.web.mvc;

import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;

/** Règles et encodage des mots de passe : les services n'encodent pas. */
@Component
public class MotsDePasse {
    private final PasswordEncoder encodeur;

    public MotsDePasse(PasswordEncoder encodeur) { this.encodeur = encodeur; }

    public void verifier(String motDePasse, boolean obligatoire, BindingResult resultat) {
        if (motDePasse == null || motDePasse.isBlank()) {
            if (obligatoire) resultat.rejectValue("motDePasse", "vide", "Le mot de passe est obligatoire");
        } else if (motDePasse.length() < 8) {
            resultat.rejectValue("motDePasse", "court", "8 caractères minimum");
        } else if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            resultat.rejectValue("motDePasse", "long", "Mot de passe trop long (limite de BCrypt)");
        }
    }

    /** Champ vide : renvoie null, et le service garde alors l'ancien mot de passe. */
    public String encoder(String motDePasse) {
        return motDePasse == null || motDePasse.isBlank() ? null : encodeur.encode(motDePasse);
    }
}
