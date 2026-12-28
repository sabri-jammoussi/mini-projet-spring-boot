package tn.iit.stages.domaine.modele;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Reunion extends ElementSuivi {

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false)
    private String objet;

    @Column(nullable = false)
    private String lieu;

    @Column(length = 1000)
    private String compteRendu;

    protected Reunion() {
    }

    Reunion(Stage stage, LocalDateTime dateHeure, String objet, String lieu, String compteRendu) {
        super(stage);
        modifier(dateHeure, objet, lieu, compteRendu);
    }

    final void modifier(LocalDateTime dateHeure, String objet, String lieu, String compteRendu) {
        this.dateHeure = dateHeure;
        this.objet = objet;
        this.lieu = lieu;
        this.compteRendu = compteRendu;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public String getObjet() {
        return objet;
    }

    public String getLieu() {
        return lieu;
    }

    public String getCompteRendu() {
        return compteRendu;
    }
}
