package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.stages.domain.Enseignant;

public class EnseignantForm extends PersonneForm {
    @NotBlank(message = "Le département est obligatoire")
    @Size(max = 120, message = "120 caractères maximum")
    private String departement;

    @NotBlank(message = "La spécialité est obligatoire")
    @Size(max = 120, message = "120 caractères maximum")
    private String specialite;

    public static EnseignantForm depuis(Enseignant e) {
        EnseignantForm form = new EnseignantForm();
        form.setNom(e.getNom());
        form.setPrenom(e.getPrenom());
        form.setEmail(e.getEmail());
        form.setDepartement(e.getDepartement());
        form.setSpecialite(e.getSpecialite());
        return form;
    }

    public Enseignant versEntite(String motDePasseEncode) {
        return new Enseignant(getNom().trim(), getPrenom().trim(), getEmail().trim(), motDePasseEncode,
                departement.trim(), specialite.trim());
    }

    public String getDepartement() { return departement; }
    public void setDepartement(String departement) { this.departement = departement; }
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
}
