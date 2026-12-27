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
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.mvc.form.EtudiantForm;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {
    private static final String DOUBLON = "Cet email ou ce matricule est déjà utilisé.";

    private final EtudiantService etudiants;
    private final MotsDePasse motsDePasse;

    public EtudiantController(EtudiantService etudiants, MotsDePasse motsDePasse) {
        this.etudiants = etudiants;
        this.motsDePasse = motsDePasse;
    }

    @GetMapping
    public String liste(Model modele) {
        modele.addAttribute("etudiants", etudiants.lister());
        return "admin/etudiants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model modele) {
        modele.addAttribute("form", new EtudiantForm());
        return "admin/etudiant-form";
    }

    @GetMapping("/{id}")
    public String modification(@PathVariable Long id, Model modele) {
        modele.addAttribute("form", EtudiantForm.depuis(trouver(id)));
        modele.addAttribute("id", id);
        return "admin/etudiant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EtudiantForm form, BindingResult resultat,
                        RedirectAttributes flash) {
        motsDePasse.verifier(form.getMotDePasse(), true, resultat);
        if (resultat.hasErrors()) return "admin/etudiant-form";
        try {
            etudiants.creer(form.versEntite(motsDePasse.encoder(form.getMotDePasse())));
        } catch (DataIntegrityViolationException e) {
            resultat.reject("doublon", DOUBLON);
            return "admin/etudiant-form";
        }
        flash.addFlashAttribute("succes", "Étudiant ajouté.");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EtudiantForm form,
                           BindingResult resultat, Model modele, RedirectAttributes flash) {
        motsDePasse.verifier(form.getMotDePasse(), false, resultat);
        modele.addAttribute("id", id);
        if (resultat.hasErrors()) return "admin/etudiant-form";
        try {
            etudiants.modifier(id, form.versEntite(motsDePasse.encoder(form.getMotDePasse())));
        } catch (DataIntegrityViolationException e) {
            resultat.reject("doublon", DOUBLON);
            return "admin/etudiant-form";
        }
        flash.addFlashAttribute("succes", "Étudiant modifié.");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        try {
            etudiants.supprimer(id);
            flash.addFlashAttribute("succes", "Étudiant supprimé.");
        } catch (DataIntegrityViolationException e) {
            flash.addFlashAttribute("erreur", "Impossible de supprimer un étudiant qui a un stage.");
        }
        return "redirect:/admin/etudiants";
    }

    private Etudiant trouver(Long id) {
        return etudiants.trouver(id).orElseThrow(() -> new RessourceIntrouvable("Étudiant introuvable"));
    }
}
