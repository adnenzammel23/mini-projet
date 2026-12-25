package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "reunions")
public class Reunion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;
    @Column(name = "lieu_ou_lien", length = 300)
    private String lieuOuLien;
    @Column(length = 4000)
    private String compteRendu;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReunion statut = StatutReunion.PLANIFIEE;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    protected Reunion() { }
    public Reunion(LocalDateTime dateHeure, String lieuOuLien) { this.dateHeure = dateHeure; this.lieuOuLien = lieuOuLien; }
    public Long getId() { return id; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public String getLieuOuLien() { return lieuOuLien; }
    public void setLieuOuLien(String lieuOuLien) { this.lieuOuLien = lieuOuLien; }
    public String getCompteRendu() { return compteRendu; }
    public void setCompteRendu(String compteRendu) { this.compteRendu = compteRendu; }
    public StatutReunion getStatut() { return statut; }
    public void setStatut(StatutReunion statut) { this.statut = statut; }
    public Stage getStage() { return stage; }
    void setStage(Stage stage) { this.stage = stage; }
}
