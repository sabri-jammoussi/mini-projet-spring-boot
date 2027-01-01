package tn.iit.stages.infrastructure.demo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    // Le même pour tous : ces comptes ne servent qu'à la démonstration.
    private final String motDePasse;

    DonneesDemo(EtudiantRepository etudiants, EnseignantRepository enseignants, EntrepriseRepository entreprises,
                StageRepository stages, PasswordEncoder encodeur, @Value("${app.demo-password}") String motDePasse) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.motDePasse = encodeur.encode(motDePasse);
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (etudiants.count() > 0) {
            return;
        }
        LocalDate jour = LocalDate.now();
        LocalDateTime maintenant = LocalDateTime.now();

        Enseignant zayeni = enseignant("Zayeni", "Mohamed", "mohamed.zayeni@iit.example", "Génie logiciel");
        Enseignant manaa = enseignant("Manaa", "Mohamed", "mohamed.manaa@iit.example", "Réseaux et systèmes");
        Enseignant abelmoula = enseignant("Abelmoula", "Karim", "karim.abelmoula@iit.example", "Data science");
        Enseignant taktak = enseignant("Taktak", "Said", "said.taktak@iit.example", "Bases de données");

        Entreprise atlas = entreprises.save(
                new Entreprise("Atlas Logiciels", "Édition logicielle", "Sfax", "rh@atlas.example"));
        Entreprise medina = entreprises.save(
                new Entreprise("Médina Cloud", "Hébergement", "Tunis", "stages@medina.example"));
        Entreprise oliveraie = entreprises.save(
                new Entreprise("Oliveraie Connectée", "Agritech", "Sousse", "contact@oliveraie.example"));

        Etudiant sabri = etudiant("IIT-2601", "Jammoussi", "Sabri", "sabri.jammoussi@iit.example", "Génie informatique", zayeni);
        Etudiant hassen = etudiant("IIT-2602", "Charfi", "Hassen", "hassen.charfi@iit.example", "Génie informatique", zayeni);
        Etudiant mahdi = etudiant("IIT-2603", "Masmoudi", "Mahdi", "mahdi.masmoudi@iit.example", "Data science", manaa);
        Etudiant ahmed = etudiant("IIT-2604", "Rekik", "Ahmed", "ahmed.rekik@iit.example", "Data science", zayeni);
        etudiant("IIT-2605", "Gaddour", "Melek", "melek.gaddour@iit.example", "Génie informatique", null);
        etudiant("IIT-2606", "Guidara", "Najemdine", "najemdine.guidara@iit.example", "Génie informatique", abelmoula);
        etudiant("IIT-2607", "Ayedi", "Taha", "taha.ayedi@iit.example", "Data science", taktak);
        etudiant("IIT-2608", "Abid", "Ahmed", "ahmed.abid@iit.example", "Génie informatique", abelmoula);

        Stage plateforme = new Stage(sabri, atlas, "Refonte du portail client en Spring Boot",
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

        Stage supervision = new Stage(hassen, medina, "Supervision d'une grappe de conteneurs",
                jour.plusWeeks(3), jour.plusWeeks(19));
        stages.save(supervision);

        Stage irrigation = new Stage(mahdi, oliveraie, "Prévision des besoins en irrigation",
                jour.minusWeeks(22), jour.minusWeeks(3));
        franchir(irrigation, 5, jour.minusWeeks(20));
        irrigation.declarerAvancement(100, "Rapport remis et soutenance passée.", maintenant.minusWeeks(3));
        stages.save(irrigation);

        Stage recommandation = new Stage(ahmed, atlas, "Moteur de recommandation de produits",
                jour.minusWeeks(5), jour.plusWeeks(11));
        franchir(recommandation, 1, jour.minusWeeks(4));
        recommandation.declarerAvancement(15, "Étude comparative des algorithmes.", maintenant.minusWeeks(1));
        stages.save(recommandation);
    }

    private Enseignant enseignant(String nom, String prenom, String email, String specialite) {
        Enseignant enseignant = new Enseignant(nom, prenom, email, specialite);
        enseignant.definirMotDePasse(motDePasse);
        return enseignants.save(enseignant);
    }

    private Etudiant etudiant(String matricule, String nom, String prenom, String email, String filiere, Enseignant encadrant) {
        Etudiant etudiant = new Etudiant(matricule, nom, prenom, email, filiere);
        etudiant.affecterA(encadrant);
        etudiant.definirMotDePasse(motDePasse);
        return etudiants.save(etudiant);
    }

    private void franchir(Stage stage, int nombre, LocalDate premiere) {
        Stream.of(TypeEtape.values()).limit(nombre)
                .forEach(type -> stage.validerEtape(type, premiere.plusWeeks(type.ordinal() * 3L)));
    }
}
