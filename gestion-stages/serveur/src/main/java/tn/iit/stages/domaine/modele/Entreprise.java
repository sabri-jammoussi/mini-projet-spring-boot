package tn.iit.stages.domaine.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String raisonSociale;

    @Column(nullable = false)
    private String secteur;

    @Column(nullable = false)
    private String ville;

    @Column(nullable = false)
    private String email;

    protected Entreprise() {
    }

    public Entreprise(String raisonSociale, String secteur, String ville, String email) {
        modifier(raisonSociale, secteur, ville, email);
    }

    public final void modifier(String raisonSociale, String secteur, String ville, String email) {
        this.raisonSociale = raisonSociale;
        this.secteur = secteur;
        this.ville = ville;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public String getSecteur() {
        return secteur;
    }

    public String getVille() {
        return ville;
    }

    public String getEmail() {
        return email;
    }
}
