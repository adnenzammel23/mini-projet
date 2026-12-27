package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.stages.domain.Entreprise;

public class EntrepriseForm {
    @NotBlank(message = "La raison sociale est obligatoire")
    @Size(max = 180, message = "180 caractères maximum")
    private String raisonSociale;

    @Size(max = 120, message = "120 caractères maximum")
    private String secteur;

    @Size(max = 255, message = "255 caractères maximum")
    private String adresse;

    @Email(message = "Email invalide")
    @Size(max = 180, message = "180 caractères maximum")
    private String emailContact;

    public static EntrepriseForm depuis(Entreprise e) {
        EntrepriseForm form = new EntrepriseForm();
        form.setRaisonSociale(e.getRaisonSociale());
        form.setSecteur(e.getSecteur());
        form.setAdresse(e.getAdresse());
        form.setEmailContact(e.getEmailContact());
        return form;
    }

    public Entreprise versEntite() {
        return new Entreprise(raisonSociale.trim(), secteur, adresse, emailContact);
    }

    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }
    public String getSecteur() { return secteur; }
    public void setSecteur(String secteur) { this.secteur = secteur; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getEmailContact() { return emailContact; }
    public void setEmailContact(String emailContact) { this.emailContact = emailContact; }
}
