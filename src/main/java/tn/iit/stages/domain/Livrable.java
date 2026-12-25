package tn.iit.stages.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

@Entity
@Table(name = "livrables")
public class Livrable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    @Column(nullable = false, length = 180)
    private String titre;
    @NotBlank
    @Pattern(regexp = "https?://.+", message = "Le lien doit commencer par http:// ou https://")
    @Column(nullable = false, length = 1000)
    private String url;
    @NotNull
    @Column(name = "date_depot", nullable = false)
    private LocalDateTime dateDepot;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    protected Livrable() { }
    public Livrable(String titre, String url, LocalDateTime dateDepot) {
        this.titre = titre; this.url = url; this.dateDepot = dateDepot;
    }
    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public LocalDateTime getDateDepot() { return dateDepot; }
    public void setDateDepot(LocalDateTime dateDepot) { this.dateDepot = dateDepot; }
    public Stage getStage() { return stage; }
    void setStage(Stage stage) { this.stage = stage; }
}
