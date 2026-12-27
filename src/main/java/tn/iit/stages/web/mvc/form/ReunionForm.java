package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import tn.iit.stages.domain.Reunion;
import tn.iit.stages.domain.StatutReunion;

public class ReunionForm {
    @NotNull(message = "La date et l'heure sont obligatoires")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateHeure;

    @Size(max = 300, message = "300 caractères maximum")
    private String lieuOuLien;

    @Size(max = 4000, message = "4000 caractères maximum")
    private String compteRendu;

    @NotNull(message = "Choisissez un statut")
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    public Reunion versEntite() {
        Reunion reunion = new Reunion(dateHeure, lieuOuLien);
        reunion.setCompteRendu(compteRendu);
        reunion.setStatut(statut);
        return reunion;
    }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public String getLieuOuLien() { return lieuOuLien; }
    public void setLieuOuLien(String lieuOuLien) { this.lieuOuLien = lieuOuLien; }
    public String getCompteRendu() { return compteRendu; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
    public StatutReunion getStatut() { return statut; }
    public void setStatut(StatutReunion statut) { this.statut = statut; }
}
