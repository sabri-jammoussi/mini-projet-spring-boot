package tn.iit.stages.domaine.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Enseignant extends Personne {

    @Column(nullable = false)
    private String specialite;

    protected Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email, String specialite) {
        super(nom, prenom, email);
        this.specialite = specialite;
    }

    public void modifier(String nom, String prenom, String email, String specialite) {
        changerIdentite(nom, prenom, email);
        this.specialite = specialite;
    }

    public String getSpecialite() {
        return specialite;
    }
}
