package tn.iit.stages.web.mvc;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.mvc.form.EnseignantForm;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {
    private static final String DOUBLON = "Cet email est déjà utilisé.";

    private final EnseignantService enseignants;
    private final MotsDePasse motsDePasse;

    public EnseignantController(EnseignantService enseignants, MotsDePasse motsDePasse) {
        this.enseignants = enseignants;
        this.motsDePasse = motsDePasse;
    }

    @GetMapping
    public String liste(Model modele) {
        modele.addAttribute("enseignants", enseignants.lister());
        return "admin/enseignants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model modele) {
        modele.addAttribute("form", new EnseignantForm());
        return "admin/enseignant-form";
    }

    @GetMapping("/{id}")
    public String modification(@PathVariable Long id, Model modele) {
        modele.addAttribute("form", EnseignantForm.depuis(trouver(id)));
        modele.addAttribute("id", id);
        return "admin/enseignant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EnseignantForm form, BindingResult resultat,
                        RedirectAttributes flash) {
        motsDePasse.verifier(form.getMotDePasse(), true, resultat);
        if (resultat.hasErrors()) return "admin/enseignant-form";
        try {
            enseignants.creer(form.versEntite(motsDePasse.encoder(form.getMotDePasse())));
        } catch (DataIntegrityViolationException e) {
            resultat.reject("doublon", DOUBLON);
            return "admin/enseignant-form";
        }
        flash.addFlashAttribute("succes", "Enseignant ajouté.");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EnseignantForm form,
                           BindingResult resultat, Model modele, RedirectAttributes flash) {
        motsDePasse.verifier(form.getMotDePasse(), false, resultat);
        modele.addAttribute("id", id);
        if (resultat.hasErrors()) return "admin/enseignant-form";
        try {
            enseignants.modifier(id, form.versEntite(motsDePasse.encoder(form.getMotDePasse())));
        } catch (DataIntegrityViolationException e) {
            resultat.reject("doublon", DOUBLON);
            return "admin/enseignant-form";
        }
        flash.addFlashAttribute("succes", "Enseignant modifié.");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        try {
            enseignants.supprimer(id);
            flash.addFlashAttribute("succes", "Enseignant supprimé.");
        } catch (RegleMetierViolee e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            flash.addFlashAttribute("erreur", "Impossible de supprimer un enseignant affecté à un stage.");
        }
        return "redirect:/admin/enseignants";
    }

    private Enseignant trouver(Long id) {
        return enseignants.trouver(id).orElseThrow(() -> new RessourceIntrouvable("Enseignant introuvable"));
    }
}
