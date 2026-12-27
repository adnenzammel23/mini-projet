package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.stages.domain.Etudiant;

public class EtudiantForm extends PersonneForm {
    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 40, message = "40 caractères maximum")
    private String matricule;

    @NotBlank(message = "La filière est obligatoire")
    @Size(max = 120, message = "120 caractères maximum")
    private String filiere;

    @NotBlank(message = "Le niveau est obligatoire")
    @Size(max = 40, message = "40 caractères maximum")
    private String niveau;

    public static EtudiantForm depuis(Etudiant e) {
        EtudiantForm form = new EtudiantForm();
        form.setNom(e.getNom());
        form.setPrenom(e.getPrenom());
        form.setEmail(e.getEmail());
        form.setMatricule(e.getMatricule());
        form.setFiliere(e.getFiliere());
        form.setNiveau(e.getNiveau());
        return form;
    }

    public Etudiant versEntite(String motDePasseEncode) {
        return new Etudiant(getNom().trim(), getPrenom().trim(), getEmail().trim(), motDePasseEncode,
                matricule.trim(), filiere.trim(), niveau.trim());
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
