package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "enseignants")
public class Enseignant extends Utilisateur {
    @NotBlank
    @Column(nullable = false, length = 120)
    private String departement;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String specialite;

    protected Enseignant() { }

    public Enseignant(String nom, String prenom, String email, String motDePasse, String departement, String specialite) {
        super(nom, prenom, email, motDePasse, Role.ENSEIGNANT);
        this.departement = departement;
        this.specialite = specialite;
    }

    public String getDepartement() { return departement; }
    public void setDepartement(String departement) { this.departement = departement; }
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
}
