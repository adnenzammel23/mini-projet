package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "entreprises")
public class Entreprise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "raison_sociale", nullable = false, unique = true, length = 180)
    private String raisonSociale;

    @Column(length = 120)
    private String secteur;

    @Column(length = 255)
    private String adresse;

    @Email
    @Column(name = "email_contact", length = 180)
    private String emailContact;

    protected Entreprise() { }

    public Entreprise(String raisonSociale, String secteur, String adresse, String emailContact) {
        this.raisonSociale = raisonSociale;
        this.secteur = secteur;
        this.adresse = adresse;
        this.emailContact = emailContact;
    }

    public Long getId() { return id; }
    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }
    public String getSecteur() { return secteur; }
    public void setSecteur(String secteur) { this.secteur = secteur; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getEmailContact() { return emailContact; }
    public void setEmailContact(String emailContact) { this.emailContact = emailContact; }
}
