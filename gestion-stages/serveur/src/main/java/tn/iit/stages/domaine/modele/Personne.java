package tn.iit.stages.domaine.modele;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Personne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String email;

    // Empreinte du mot de passe. Sans elle, la personne ne peut pas se connecter.
    private String motDePasse;

    protected Personne() {
    }

    protected Personne(String nom, String prenom, String email) {
        changerIdentite(nom, prenom, email);
    }

    protected final void changerIdentite(String nom, String prenom, String email) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    public void definirMotDePasse(String empreinte) {
        this.motDePasse = empreinte;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
