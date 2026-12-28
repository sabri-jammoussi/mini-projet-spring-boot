package tn.iit.stages.domaine.modele;

import java.text.Normalizer;
import java.util.Locale;
import java.util.stream.Stream;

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

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    // Chaque mot cherché doit apparaître, sans tenir compte de l'ordre, des accents ni des majuscules.
    public boolean correspondA(String recherche) {
        String texte = simplifier(texteRecherche());
        return Stream.of(simplifier(recherche).strip().split("\\s+")).allMatch(texte::contains);
    }

    protected String texteRecherche() {
        return getNomComplet();
    }

    private static String simplifier(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
