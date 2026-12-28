package tn.iit.stages.infrastructure.demo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.TypeEtape;
import tn.iit.stages.domaine.modele.TypeObservation;
import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EntrepriseRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

// Remplit une base vide avec des données fictives pour la démonstration.
@Component
@ConditionalOnBooleanProperty("app.demo")
class DonneesDemo implements ApplicationRunner {

    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    DonneesDemo(EtudiantRepository etudiants, EnseignantRepository enseignants, EntrepriseRepository entreprises,
                StageRepository stages) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (etudiants.count() > 0) {
            return;
        }
        LocalDate jour = LocalDate.now();
        LocalDateTime maintenant = LocalDateTime.now();

        Enseignant leila = enseignants.save(
                new Enseignant("Mansour", "Leïla", "leila.mansour@iit.example", "Génie logiciel"));
        Enseignant karim = enseignants.save(
                new Enseignant("Trabelsi", "Karim", "karim.trabelsi@iit.example", "Réseaux et systèmes"));

        Entreprise atlas = entreprises.save(
                new Entreprise("Atlas Logiciels", "Édition logicielle", "Sfax", "rh@atlas.example"));
        Entreprise medina = entreprises.save(
                new Entreprise("Médina Cloud", "Hébergement", "Tunis", "stages@medina.example"));
        Entreprise oliveraie = entreprises.save(
                new Entreprise("Oliveraie Connectée", "Agritech", "Sousse", "contact@oliveraie.example"));

        Etudiant amine = etudiant("IIT-2601", "Ben Salah", "Amine", "amine.bensalah@iit.example", "Génie informatique", leila);
        Etudiant sarra = etudiant("IIT-2602", "Gharbi", "Sarra", "sarra.gharbi@iit.example", "Génie informatique", leila);
        Etudiant youssef = etudiant("IIT-2603", "Jaziri", "Youssef", "youssef.jaziri@iit.example", "Data science", karim);
        Etudiant ines = etudiant("IIT-2604", "Kallel", "Inès", "ines.kallel@iit.example", "Data science", leila);
        etudiant("IIT-2605", "Mzoughi", "Rami", "rami.mzoughi@iit.example", "Génie informatique", null);

        Stage plateforme = new Stage(amine, atlas, "Refonte du portail client en Spring Boot",
                jour.minusWeeks(9), jour.plusWeeks(7));
        franchir(plateforme, 2, jour.minusWeeks(8));
        plateforme.declarerAvancement(20, "Prise en main du code existant et recueil des besoins.", maintenant.minusWeeks(7));
        plateforme.declarerAvancement(45, "Module de connexion et catalogue terminés.", maintenant.minusWeeks(2));
        plateforme.deposerLivrable("Cahier des charges", "Version validée par l'entreprise.",
                "https://exemple.example/cahier-des-charges.pdf", maintenant.minusWeeks(6));
        plateforme.ajouterObservation(TypeObservation.OBSERVATION, "Bon rythme, périmètre bien compris.", maintenant.minusWeeks(5));
        plateforme.ajouterObservation(TypeObservation.RECOMMANDATION, "Ajouter des tests d'intégration avant la suite.", maintenant.minusWeeks(1));
        plateforme.planifierReunion(maintenant.minusWeeks(5).withHour(10).withMinute(0), "Point de lancement", "Bureau B12", "Planning accepté.");
        plateforme.planifierReunion(maintenant.plusDays(4).withHour(14).withMinute(30), "Revue de mi-parcours", "Visioconférence", null);
        stages.save(plateforme);

        Stage supervision = new Stage(sarra, medina, "Supervision d'une grappe de conteneurs",
                jour.plusWeeks(3), jour.plusWeeks(19));
        stages.save(supervision);

        Stage irrigation = new Stage(youssef, oliveraie, "Prévision des besoins en irrigation",
                jour.minusWeeks(22), jour.minusWeeks(3));
        franchir(irrigation, 5, jour.minusWeeks(20));
        irrigation.declarerAvancement(100, "Rapport remis et soutenance passée.", maintenant.minusWeeks(3));
        stages.save(irrigation);

        Stage recommandation = new Stage(ines, atlas, "Moteur de recommandation de produits",
                jour.minusWeeks(5), jour.plusWeeks(11));
        franchir(recommandation, 1, jour.minusWeeks(4));
        recommandation.declarerAvancement(15, "Étude comparative des algorithmes.", maintenant.minusWeeks(1));
        stages.save(recommandation);
    }

    private Etudiant etudiant(String matricule, String nom, String prenom, String email, String filiere, Enseignant encadrant) {
        Etudiant etudiant = new Etudiant(matricule, nom, prenom, email, filiere);
        etudiant.affecterA(encadrant);
        return etudiants.save(etudiant);
    }

    private void franchir(Stage stage, int nombre, LocalDate premiere) {
        Stream.of(TypeEtape.values()).limit(nombre)
                .forEach(type -> stage.validerEtape(type, premiere.plusWeeks(type.ordinal() * 3L)));
    }
}
