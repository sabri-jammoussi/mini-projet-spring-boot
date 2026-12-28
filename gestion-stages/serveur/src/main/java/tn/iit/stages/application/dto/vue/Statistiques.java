package tn.iit.stages.application.dto.vue;

import java.util.List;

public record Statistiques(int totalStages, int pourcentageMoyen, long etudiantsSansStage, long etudiantsSansEncadrant,
                           List<Repartition> parStatut, List<Repartition> parEtape, List<Repartition> parEntreprise) {
}
