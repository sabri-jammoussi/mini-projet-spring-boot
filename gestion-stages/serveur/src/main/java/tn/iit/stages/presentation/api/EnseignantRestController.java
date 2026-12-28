package tn.iit.stages.presentation.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import tn.iit.stages.application.dto.saisie.ObservationSaisie;
import tn.iit.stages.application.dto.saisie.ReunionSaisie;
import tn.iit.stages.application.dto.vue.EnseignantVue;
import tn.iit.stages.application.dto.vue.EtudiantEncadre;
import tn.iit.stages.application.dto.vue.StageFiche;
import tn.iit.stages.application.service.EncadrementService;
import tn.iit.stages.application.service.EnseignantService;
import tn.iit.stages.domaine.modele.TypeEtape;

// Chaque commande renvoie la fiche à jour, ce qui évite un second appel au client.
@RestController
@RequestMapping("/api/enseignants")
class EnseignantRestController {

    private final EnseignantService enseignants;
    private final EncadrementService encadrement;

    EnseignantRestController(EnseignantService enseignants, EncadrementService encadrement) {
        this.enseignants = enseignants;
        this.encadrement = encadrement;
    }

    @GetMapping
    List<EnseignantVue> rechercher(@RequestParam(defaultValue = "") String recherche) {
        return enseignants.rechercher(recherche);
    }

    @GetMapping("/{id}")
    EnseignantVue consulter(@PathVariable Long id) {
        return enseignants.consulter(id);
    }

    @GetMapping("/{id}/etudiants")
    List<EtudiantEncadre> listerEtudiants(@PathVariable Long id) {
        return encadrement.listerEtudiants(id);
    }

    @GetMapping("/{id}/stages/{stageId}")
    StageFiche consulterStage(@PathVariable Long id, @PathVariable Long stageId) {
        return encadrement.consulterStage(id, stageId);
    }

    @PostMapping("/{id}/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    StageFiche planifierReunion(@PathVariable Long id, @PathVariable Long stageId,
                                @Valid @RequestBody ReunionSaisie saisie) {
        encadrement.planifierReunion(id, stageId, saisie);
        return encadrement.consulterStage(id, stageId);
    }

    @PutMapping("/{id}/stages/{stageId}/reunions/{reunionId}")
    StageFiche modifierReunion(@PathVariable Long id, @PathVariable Long stageId, @PathVariable Long reunionId,
                               @Valid @RequestBody ReunionSaisie saisie) {
        encadrement.modifierReunion(id, stageId, reunionId, saisie);
        return encadrement.consulterStage(id, stageId);
    }

    @DeleteMapping("/{id}/stages/{stageId}/reunions/{reunionId}")
    StageFiche annulerReunion(@PathVariable Long id, @PathVariable Long stageId, @PathVariable Long reunionId) {
        encadrement.annulerReunion(id, stageId, reunionId);
        return encadrement.consulterStage(id, stageId);
    }

    @PostMapping("/{id}/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    StageFiche ajouterObservation(@PathVariable Long id, @PathVariable Long stageId,
                                  @Valid @RequestBody ObservationSaisie saisie) {
        encadrement.ajouterObservation(id, stageId, saisie);
        return encadrement.consulterStage(id, stageId);
    }

    @PutMapping("/{id}/stages/{stageId}/etapes/{etape}/validation")
    StageFiche validerEtape(@PathVariable Long id, @PathVariable Long stageId, @PathVariable TypeEtape etape) {
        encadrement.validerEtape(id, stageId, etape);
        return encadrement.consulterStage(id, stageId);
    }
}
