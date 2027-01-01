package tn.iit.stages.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etape;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.StatutStage;
import tn.iit.stages.domaine.modele.TypeEtape;

class StageTest {

    private static final LocalDate DEBUT = LocalDate.of(2027, 2, 1);
    private static final LocalDate FIN = LocalDate.of(2027, 6, 1);

    private final Etudiant etudiant = new Etudiant("T-1", "Nom", "Prénom", "e@iit.example", "GI");
    private final Entreprise entreprise = new Entreprise("Test", "IT", "Sfax", "t@test.example");
    private final Stage stage = new Stage(etudiant, entreprise, "Sujet", DEBUT, FIN);

    @Test
    void unNouveauStageContientToutesLesEtapesNonValidees() {
        assertThat(stage.getEtapes()).extracting(Etape::getType).containsExactly(TypeEtape.values());
        assertThat(stage.getEtapes()).noneMatch(Etape::estValidee);
    }

    @Test
    void lesEtapesSeValidentDansLOrdre() {
        assertThatThrownBy(() -> stage.validerEtape(TypeEtape.RAPPORT, DEBUT))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("Démarrage");

        stage.validerEtape(TypeEtape.DEMARRAGE, DEBUT);

        assertThat(stage.getEtapes().get(0).getDateValidation()).isEqualTo(DEBUT);
    }

    @Test
    void leStatutSuitLesDatesPuisLesEtapes() {
        assertThat(stage.statutAu(DEBUT.minusDays(1))).isEqualTo(StatutStage.A_VENIR);
        assertThat(stage.statutAu(DEBUT)).isEqualTo(StatutStage.EN_COURS);

        for (TypeEtape type : TypeEtape.values()) {
            stage.validerEtape(type, FIN);
        }

        assertThat(stage.statutAu(FIN)).isEqualTo(StatutStage.TERMINE);
    }

    @Test
    void unStageTermineNAccepteAucuneNouvelleReunion() {
        stage.planifierReunion(FIN.atTime(10, 0), "Point", "Bureau", null);
        for (TypeEtape type : TypeEtape.values()) {
            stage.validerEtape(type, FIN);
        }

        assertThatThrownBy(() -> stage.planifierReunion(FIN.plusDays(1).atTime(10, 0), "Bilan", "Bureau", null))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("terminé");
        assertThat(stage.getReunions()).hasSize(1);
    }

    @Test
    void laFinDoitSuivreLeDebut() {
        assertThatThrownBy(() -> stage.modifier(entreprise, "Sujet", FIN, DEBUT))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unLivrableVideEstRefuse() {
        assertThatThrownBy(() -> stage.deposerLivrable("Rapport", null, null, LocalDateTime.now()))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void lePourcentageEstCeluiDeLaDerniereDeclaration() {
        assertThat(stage.getPourcentage()).isZero();

        stage.declarerAvancement(30, "Analyse", LocalDateTime.now());
        stage.declarerAvancement(55, "Développement", LocalDateTime.now());

        assertThat(stage.getPourcentage()).isEqualTo(55);
    }
}
