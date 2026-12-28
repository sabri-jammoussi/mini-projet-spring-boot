package tn.iit.stages.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Etudiant;

class RecherchePersonneTest {

    private final Enseignant leila = new Enseignant("Mansour", "Leïla", "leila@iit.example", "GL");
    private final Etudiant ines = new Etudiant("IIT-2604", "Ben Salah", "Inès", "ines@iit.example", "GI");

    @Test
    void laRechercheIgnoreLesAccentsLesMajusculesEtLOrdre() {
        assertThat(leila.correspondA("LEILA")).isTrue();
        assertThat(leila.correspondA("  mans leï ")).isTrue();
        assertThat(ines.correspondA("salah ines")).isTrue();
        assertThat(leila.correspondA("")).isTrue();
    }

    @Test
    void tousLesMotsDoiventCorrespondre() {
        assertThat(leila.correspondA("leila trabelsi")).isFalse();
    }

    @Test
    void unEtudiantSeRetrouveAussiParSonMatricule() {
        assertThat(ines.correspondA("iit-2604")).isTrue();
        assertThat(ines.correspondA("ines@iit")).isFalse();
    }
}
