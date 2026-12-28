package tn.iit.stages.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etape;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Reunion;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.TypeEtape;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@DataJpaTest
class PersistanceTest {

    @Autowired
    private TestEntityManager base;

    @Autowired
    private StageRepository stages;

    @Autowired
    private EtudiantRepository etudiants;

    private Enseignant encadrant;
    private Etudiant etudiant;
    private Entreprise entreprise;
    private Stage stage;

    @BeforeEach
    void preparer() {
        encadrant = base.persist(new Enseignant("Prof", "Un", "un@iit.example", "GL"));
        etudiant = new Etudiant("P-1", "Nom", "Prénom", "p1@iit.example", "GI");
        etudiant.affecterA(encadrant);
        etudiants.save(etudiant);
        entreprise = base.persist(new Entreprise("Accueil", "IT", "Sfax", "a@test.example"));
        stage = stages.save(new Stage(etudiant, entreprise, "Sujet", LocalDate.now(), LocalDate.now().plusMonths(4)));
        base.flush();
        base.clear();
    }

    @Test
    void leStageEnregistreSesEtapesDansLOrdre() {
        assertThat(stages.findById(stage.getId()).orElseThrow().getEtapes())
                .extracting(Etape::getType).containsExactly(TypeEtape.values());
    }

    @Test
    void annulerUneReunionLaSupprimeDeLaBase() {
        Stage charge = stages.findById(stage.getId()).orElseThrow();
        charge.planifierReunion(LocalDateTime.now(), "Point", "Bureau", null);
        base.flush();
        Long reunionId = charge.getReunions().get(0).getId();

        charge.annulerReunion(reunionId);
        base.flush();
        base.clear();

        assertThat(base.find(Reunion.class, reunionId)).isNull();
    }

    @Test
    void unStageNEstVisibleQueParSonEncadrant() {
        Enseignant autre = base.persist(new Enseignant("Prof", "Deux", "deux@iit.example", "BD"));

        assertThat(stages.findByIdAndEtudiantEncadrantId(stage.getId(), encadrant.getId())).isPresent();
        assertThat(stages.findByIdAndEtudiantEncadrantId(stage.getId(), autre.getId())).isEmpty();
    }

    @Test
    void unEtudiantNAQuUnSeulStage() {
        Etudiant existant = etudiants.findById(etudiant.getId()).orElseThrow();
        Entreprise accueil = base.find(Entreprise.class, entreprise.getId());

        assertThatThrownBy(() -> {
            stages.save(new Stage(existant, accueil, "Second", LocalDate.now(), LocalDate.now().plusMonths(1)));
            base.flush();
        }).isInstanceOf(RuntimeException.class);
    }

    @Test
    void supprimerUnStageConserveLEtudiant() {
        stages.delete(stages.findById(stage.getId()).orElseThrow());
        base.flush();
        base.clear();

        assertThat(stages.existsByEtudiantId(etudiant.getId())).isFalse();
        assertThat(etudiants.findById(etudiant.getId())).isPresent();
    }
}
