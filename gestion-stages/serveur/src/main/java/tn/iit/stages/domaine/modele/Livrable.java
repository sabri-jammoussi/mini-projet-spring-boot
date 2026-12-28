package tn.iit.stages.domaine.modele;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Livrable extends ElementSuivi {

    @Column(nullable = false)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String lien;

    @Column(nullable = false)
    private LocalDateTime deposeLe;

    protected Livrable() {
    }

    Livrable(Stage stage, String titre, String description, String lien, LocalDateTime deposeLe) {
        super(stage);
        this.titre = titre;
        this.description = description;
        this.lien = lien;
        this.deposeLe = deposeLe;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getLien() {
        return lien;
    }

    public LocalDateTime getDeposeLe() {
        return deposeLe;
    }
}
