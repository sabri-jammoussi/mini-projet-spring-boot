package tn.iit.stages.application.dto.vue;

import java.time.LocalDate;
import java.util.List;

import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.StatutStage;

public record StageResume(Long id, String sujet, String etudiant, String entreprise, LocalDate dateDebut,
                          LocalDate dateFin, StatutStage statut, String libelleStatut, int pourcentage,
                          List<EtapeVue> etapes) {

    public static StageResume de(Stage stage) {
        StatutStage statut = stage.statutAu(LocalDate.now());
        return new StageResume(stage.getId(), stage.getSujet(), stage.getEtudiant().getNomComplet(),
                stage.getEntreprise().getRaisonSociale(), stage.getDateDebut(), stage.getDateFin(), statut,
                statut.getLibelle(), stage.getPourcentage(), stage.getEtapes().stream().map(EtapeVue::de).toList());
    }
}
