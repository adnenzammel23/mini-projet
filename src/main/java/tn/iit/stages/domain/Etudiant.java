package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "etudiants", uniqueConstraints = @UniqueConstraint(name = "uk_etudiant_matricule", columnNames = "matricule"))
public class Etudiant extends Utilisateur {
    @NotBlank
    @Column(nullable = false, length = 40)
    private String matricule;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String filiere;

    @NotBlank
    @Column(nullable = false, length = 40)
    private String niveau;

    protected Etudiant() { }

    public Etudiant(String nom, String prenom, String email, String motDePasse, String matricule, String filiere, String niveau) {
        super(nom, prenom, email, motDePasse, Role.ETUDIANT);
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
