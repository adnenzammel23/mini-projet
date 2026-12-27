package tn.iit.stages.web.mvc;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.web.mvc.form.AffectationForm;
import tn.iit.stages.web.mvc.form.StageForm;

@Controller
@RequestMapping("/admin/stages")
public class StageController {
    private final GestionStages gestion;
    private final StageService stages;
    private final EtudiantService etudiants;
    private final EntrepriseService entreprises;
    private final EnseignantService enseignants;

    public StageController(GestionStages gestion, StageService stages, EtudiantService etudiants,
                           EntrepriseService entreprises, EnseignantService enseignants) {
        this.gestion = gestion;
        this.stages = stages;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.enseignants = enseignants;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) StatutStage statut, Model modele) {
        modele.addAttribute("stages", gestion.lister(statut));
        modele.addAttribute("statut", statut);
        modele.addAttribute("statuts", StatutStage.values());
        return "admin/stages";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model modele) {
        modele.addAttribute("form", new StageForm());
        return formulaire(modele);
    }

    @GetMapping("/{id}")
    public String modification(@PathVariable Long id, Model modele) {
        VueStage stage = gestion.trouver(id);
        StageForm form = new StageForm();
        form.setSujet(stage.sujet());
        form.setDateDebut(stage.dateDebut());
        form.setDateFin(stage.dateFin());
        form.setStatut(stage.statut());
        form.setEtudiantId(stage.etudiantId());
        form.setEntrepriseId(stage.entrepriseId());
        modele.addAttribute("form", form);
        modele.addAttribute("id", id);
        return formulaire(modele);
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") StageForm form, BindingResult resultat,
                        Model modele, RedirectAttributes flash) {
        if (resultat.hasErrors()) return formulaire(modele);
        try {
            gestion.creer(form);
        } catch (RegleMetierViolee e) {
            resultat.reject("regle", e.getMessage());
            return formulaire(modele);
        }
        flash.addFlashAttribute("succes", "Stage créé. Vous pouvez maintenant lui affecter un enseignant.");
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("form") StageForm form,
                           BindingResult resultat, Model modele, RedirectAttributes flash) {
        modele.addAttribute("id", id);
        if (resultat.hasErrors()) return formulaire(modele);
        try {
            gestion.modifier(id, form);
        } catch (RegleMetierViolee e) {
            resultat.reject("regle", e.getMessage());
            return formulaire(modele);
        }
        flash.addFlashAttribute("succes", "Stage modifié.");
        return "redirect:/admin/stages";
    }

    @GetMapping("/{id}/affectation")
    public String affectation(@PathVariable Long id, Model modele) {
        VueStage stage = gestion.trouver(id);
        AffectationForm form = new AffectationForm();
        form.setEnseignantId(stage.encadrantId());
        modele.addAttribute("form", form);
        return pageAffectation(stage, modele);
    }

    @PostMapping("/{id}/affectation")
    public String affecter(@PathVariable Long id, @Valid @ModelAttribute("form") AffectationForm form,
                           BindingResult resultat, Model modele, RedirectAttributes flash) {
        if (resultat.hasErrors()) return pageAffectation(gestion.trouver(id), modele);
        stages.affecterEncadrant(id, form.getEnseignantId());
        flash.addFlashAttribute("succes", "Enseignant affecté.");
        return "redirect:/admin/stages";
    }

    private String formulaire(Model modele) {
        modele.addAttribute("etudiants", etudiants.lister());
        modele.addAttribute("entreprises", entreprises.lister());
        modele.addAttribute("statuts", StatutStage.values());
        return "admin/stage-form";
    }

    private String pageAffectation(VueStage stage, Model modele) {
        modele.addAttribute("stage", stage);
        modele.addAttribute("enseignants", enseignants.lister());
        return "admin/affectation";
    }
}
