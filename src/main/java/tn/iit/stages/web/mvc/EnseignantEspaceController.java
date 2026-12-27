package tn.iit.stages.web.mvc;

import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.domain.Reunion;
import tn.iit.stages.domain.StatutReunion;
import tn.iit.stages.domain.TypeObservation;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.web.mvc.form.ObservationForm;
import tn.iit.stages.web.mvc.form.ReunionForm;

@Controller
@RequestMapping("/enseignant")
public class EnseignantEspaceController {
    private final EspaceEnseignant espace;

    public EnseignantEspaceController(EspaceEnseignant espace) { this.espace = espace; }

    @GetMapping("/etudiants")
    public String etudiants(Principal principal, Model modele) {
        modele.addAttribute("stages", espace.mesStages(principal.getName()));
        return "enseignant/etudiants";
    }

    @GetMapping("/stages/{id}")
    public String stage(@PathVariable Long id, Principal principal, Model modele) {
        modele.addAttribute("observationForm", new ObservationForm());
        modele.addAttribute("reunionForm", new ReunionForm());
        return pageStage(id, principal, modele);
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}/valider")
    public String valider(@PathVariable Long id, @PathVariable Long etapeId, Principal principal,
                          RedirectAttributes flash) {
        try {
            espace.validerEtape(id, etapeId, principal.getName());
            flash.addFlashAttribute("succes", "Étape validée.");
        } catch (RegleMetierViolee e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return retour(id);
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}/renvoyer")
    public String renvoyer(@PathVariable Long id, @PathVariable Long etapeId, Principal principal,
                           RedirectAttributes flash) {
        try {
            espace.renvoyerEtape(id, etapeId, principal.getName());
            flash.addFlashAttribute("succes", "Étape renvoyée à l'étudiant.");
        } catch (RegleMetierViolee e) {
            flash.addFlashAttribute("erreur", e.getMessage());
        }
        return retour(id);
    }

    @PostMapping("/stages/{id}/observations")
    public String observation(@PathVariable Long id,
                              @Valid @ModelAttribute("observationForm") ObservationForm form,
                              BindingResult resultat, Principal principal, Model modele, RedirectAttributes flash) {
        if (resultat.hasErrors()) {
            modele.addAttribute("reunionForm", new ReunionForm());
            return pageStage(id, principal, modele);
        }
        espace.ajouterObservation(id, form, principal.getName());
        flash.addFlashAttribute("succes", "Observation ajoutée.");
        return retour(id);
    }

    @PostMapping("/stages/{id}/reunions")
    public String nouvelleReunion(@PathVariable Long id,
                                  @Valid @ModelAttribute("reunionForm") ReunionForm form,
                                  BindingResult resultat, Principal principal, Model modele,
                                  RedirectAttributes flash) {
        if (resultat.hasErrors()) {
            modele.addAttribute("observationForm", new ObservationForm());
            return pageStage(id, principal, modele);
        }
        espace.ajouterReunion(id, form, principal.getName());
        flash.addFlashAttribute("succes", "Réunion ajoutée.");
        return retour(id);
    }

    @GetMapping("/stages/{id}/reunions/{reunionId}")
    public String reunion(@PathVariable Long id, @PathVariable Long reunionId, Principal principal, Model modele) {
        Reunion reunion = espace.reunion(id, reunionId, principal.getName());
        ReunionForm form = new ReunionForm();
        form.setDateHeure(reunion.getDateHeure());
        form.setLieuOuLien(reunion.getLieuOuLien());
        form.setCompteRendu(reunion.getCompteRendu());
        form.setStatut(reunion.getStatut());
        modele.addAttribute("reunionForm", form);
        return pageReunion(id, reunionId, modele);
    }

    @PostMapping("/stages/{id}/reunions/{reunionId}")
    public String modifierReunion(@PathVariable Long id, @PathVariable Long reunionId,
                                  @Valid @ModelAttribute("reunionForm") ReunionForm form,
                                  BindingResult resultat, Principal principal, Model modele,
                                  RedirectAttributes flash) {
        // Vérifie les droits même quand le formulaire est invalide.
        espace.reunion(id, reunionId, principal.getName());
        if (resultat.hasErrors()) return pageReunion(id, reunionId, modele);
        espace.modifierReunion(id, reunionId, form, principal.getName());
        flash.addFlashAttribute("succes", "Réunion modifiée.");
        return retour(id);
    }

    private String pageStage(Long id, Principal principal, Model modele) {
        modele.addAttribute("dossier", espace.dossier(id, principal.getName()));
        modele.addAttribute("types", TypeObservation.values());
        return "enseignant/stage";
    }

    private String pageReunion(Long stageId, Long reunionId, Model modele) {
        modele.addAttribute("stageId", stageId);
        modele.addAttribute("reunionId", reunionId);
        modele.addAttribute("statuts", StatutReunion.values());
        return "enseignant/reunion";
    }

    private String retour(Long id) { return "redirect:/enseignant/stages/" + id; }
}
