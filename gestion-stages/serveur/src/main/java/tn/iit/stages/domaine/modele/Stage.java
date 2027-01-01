package tn.iit.stages.domaine.modele;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;

import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;

// Racine d'agrégat : tout le suivi passe par le stage, qui garantit ses propres règles.
@Entity
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sujet;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("rang")
    private List<Etape> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("declareLe, id")
    private List<Avancement> avancements = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("deposeLe, id")
    private List<Livrable> livrables = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("redigeeLe, id")
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateHeure, id")
    private List<Reunion> reunions = new ArrayList<>();

    protected Stage() {
    }

    public Stage(Etudiant etudiant, Entreprise entreprise, String sujet, LocalDate dateDebut, LocalDate dateFin) {
        this.etudiant = etudiant;
        modifier(entreprise, sujet, dateDebut, dateFin);
        for (TypeEtape type : TypeEtape.values()) {
            etapes.add(new Etape(this, type));
        }
    }

    public final void modifier(Entreprise entreprise, String sujet, LocalDate dateDebut, LocalDate dateFin) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new RegleMetierException("La date de fin doit suivre la date de début.");
        }
        this.entreprise = entreprise;
        this.sujet = sujet;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public void declarerAvancement(int pourcentage, String travaux, LocalDateTime date) {
        avancements.add(new Avancement(this, pourcentage, travaux, date));
    }

    public void deposerLivrable(String titre, String description, String lien, LocalDateTime date) {
        if (description == null && lien == null) {
            throw new RegleMetierException("Un livrable doit contenir une description ou un lien.");
        }
        livrables.add(new Livrable(this, titre, description, lien, date));
    }

    public void ajouterObservation(TypeObservation type, String contenu, LocalDateTime date) {
        observations.add(new Observation(this, type, contenu, date));
    }

    public void planifierReunion(LocalDateTime dateHeure, String objet, String lieu, String compteRendu) {
        if (estTermine()) {
            throw new RegleMetierException("Ce stage est terminé, aucune nouvelle réunion ne peut être planifiée.");
        }
        reunions.add(new Reunion(this, dateHeure, objet, lieu, compteRendu));
    }

    public void modifierReunion(Long reunionId, LocalDateTime dateHeure, String objet, String lieu, String compteRendu) {
        trouverReunion(reunionId).modifier(dateHeure, objet, lieu, compteRendu);
    }

    public void annulerReunion(Long reunionId) {
        reunions.remove(trouverReunion(reunionId));
    }

    // Les étapes se franchissent dans l'ordre, comme les stations d'une ligne.
    public void validerEtape(TypeEtape type, LocalDate date) {
        Etape prochaine = etapes.stream()
                .filter(etape -> !etape.estValidee())
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Toutes les étapes sont déjà validées."));
        if (prochaine.getType() != type) {
            throw new RegleMetierException(
                    "La prochaine étape à valider est « " + prochaine.getType().getLibelle() + " ».");
        }
        prochaine.valider(date);
    }

    public StatutStage statutAu(LocalDate jour) {
        if (estTermine()) {
            return StatutStage.TERMINE;
        }
        return jour.isBefore(dateDebut) ? StatutStage.A_VENIR : StatutStage.EN_COURS;
    }

    public int getPourcentage() {
        return avancements.isEmpty() ? 0 : avancements.get(avancements.size() - 1).getPourcentage();
    }

    private boolean estTermine() {
        return etapes.stream().allMatch(Etape::estValidee);
    }

    private Reunion trouverReunion(Long reunionId) {
        return reunions.stream()
                .filter(reunion -> reunion.getId().equals(reunionId))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion introuvable."));
    }

    public Long getId() {
        return id;
    }

    public String getSujet() {
        return sujet;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public List<Etape> getEtapes() {
        return Collections.unmodifiableList(etapes);
    }

    public List<Avancement> getAvancements() {
        return Collections.unmodifiableList(avancements);
    }

    public List<Livrable> getLivrables() {
        return Collections.unmodifiableList(livrables);
    }

    public List<Observation> getObservations() {
        return Collections.unmodifiableList(observations);
    }

    public List<Reunion> getReunions() {
        return Collections.unmodifiableList(reunions);
    }
}
