package tn.iit.stages.application.dto.vue;

import java.time.LocalDate;
import java.util.List;

import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.StatutStage;

public record StageFiche(Long id, String sujet, EtudiantVue etudiant, EntrepriseVue entreprise, LocalDate dateDebut,
                         LocalDate dateFin, StatutStage statut, String libelleStatut, int pourcentage,
                         List<EtapeVue> etapes, List<AvancementVue> avancements, List<LivrableVue> livrables,
                         List<ObservationVue> observations, List<ReunionVue> reunions) {

    public static StageFiche de(Stage stage) {
        StatutStage statut = stage.statutAu(LocalDate.now());
        return new StageFiche(stage.getId(), stage.getSujet(), EtudiantVue.de(stage.getEtudiant()),
                EntrepriseVue.de(stage.getEntreprise()), stage.getDateDebut(), stage.getDateFin(), statut,
                statut.getLibelle(), stage.getPourcentage(),
                stage.getEtapes().stream().map(EtapeVue::de).toList(),
                stage.getAvancements().stream().map(AvancementVue::de).toList(),
                stage.getLivrables().stream().map(LivrableVue::de).toList(),
                stage.getObservations().stream().map(ObservationVue::de).toList(),
                stage.getReunions().stream().map(ReunionVue::de).toList());
    }
}
