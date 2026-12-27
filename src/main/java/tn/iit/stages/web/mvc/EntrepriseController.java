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
import tn.iit.stages.domain.Entreprise;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;
import tn.iit.stages.web.mvc.form.EntrepriseForm;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseController {
    private static final String DOUBLON = "Cette raison sociale existe déjà.";

    private final EntrepriseService entreprises;

    public EntrepriseController(EntrepriseService entreprises) { this.entreprises = entreprises; }

    @GetMapping
    public String liste(Model modele) {
        modele.addAttribute("entreprises", entreprises.lister());
        return "admin/entreprises";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model modele) {
        modele.addAttribute("form", new EntrepriseForm());
        return "admin/entreprise-form";
    }

    @GetMapping("/{id}")
    public String modification(@PathVariable Long id, Model modele) {
        Entreprise entreprise = entreprises.trouver(id)
                .orElseThrow(() -> new RessourceIntrouvable("Entreprise introuvable"));
        modele.addAttribute("form", EntrepriseForm.depuis(entreprise));
        modele.addAttribute("id", id);
        return "admin/entreprise-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EntrepriseForm form, BindingResult resultat,
                        RedirectAttributes flash) {
        if (resultat.hasErrors()) return "admin/entreprise-form";
        try {
            entreprises.creer(form.versEntite());
        } catch (DataIntegrityViolationException e) {
            resultat.reject("doublon", DOUBLON);
            return "admin/entreprise-form";
        }
        flash.addFlashAttribute("succes", "Entreprise ajoutée.");
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") EntrepriseForm form,
                           BindingResult resultat, Model modele, RedirectAttributes flash) {
        modele.addAttribute("id", id);
        if (resultat.hasErrors()) return "admin/entreprise-form";
        try {
            entreprises.modifier(id, form.versEntite());
        } catch (DataIntegrityViolationException e) {
            resultat.reject("doublon", DOUBLON);
            return "admin/entreprise-form";
        }
        flash.addFlashAttribute("succes", "Entreprise modifiée.");
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        try {
            entreprises.supprimer(id);
            flash.addFlashAttribute("succes", "Entreprise supprimée.");
        } catch (RegleMetierViolee e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            flash.addFlashAttribute("erreur", "Impossible de supprimer une entreprise liée à un stage.");
        }
        return "redirect:/admin/entreprises";
    }
}
