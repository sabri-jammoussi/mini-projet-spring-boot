package tn.iit.stages.domaine.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

@Entity
public class Etudiant extends Personne {

    @Column(nullable = false, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String filiere;

    @ManyToOne(fetch = FetchType.LAZY)
    private Enseignant encadrant;

    protected Etudiant() {
    }

    public Etudiant(String matricule, String nom, String prenom, String email, String filiere) {
        super(nom, prenom, email);
        this.matricule = matricule;
        this.filiere = filiere;
    }

    public void modifier(String matricule, String nom, String prenom, String email, String filiere) {
        changerIdentite(nom, prenom, email);
        this.matricule = matricule;
        this.filiere = filiere;
    }

    public void affecterA(Enseignant enseignant) {
        this.encadrant = enseignant;
    }

    @Override
    protected String texteRecherche() {
        return getNomComplet() + " " + matricule;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public Enseignant getEncadrant() {
        return encadrant;
    }
}
