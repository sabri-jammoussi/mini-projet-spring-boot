package tn.iit.stages.presentation.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import tn.iit.stages.application.dto.saisie.AvancementSaisie;
import tn.iit.stages.application.dto.saisie.LivrableSaisie;
import tn.iit.stages.application.dto.vue.EtudiantVue;
import tn.iit.stages.application.dto.vue.StageFiche;
import tn.iit.stages.application.service.EtudiantService;
import tn.iit.stages.application.service.StagiaireService;

@RestController
@RequestMapping("/api/etudiants")
class EtudiantRestController {

    private final EtudiantService etudiants;
    private final StagiaireService stagiaires;

    EtudiantRestController(EtudiantService etudiants, StagiaireService stagiaires) {
        this.etudiants = etudiants;
        this.stagiaires = stagiaires;
    }

    @GetMapping
    List<EtudiantVue> rechercher(@RequestParam(defaultValue = "") String recherche) {
        return etudiants.rechercher(recherche);
    }

    @GetMapping("/{id}/stage")
    StageFiche consulterStage(@PathVariable Long id) {
        return stagiaires.consulterStage(id);
    }

    @PostMapping("/{id}/stage/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    StageFiche declarerAvancement(@PathVariable Long id, @Valid @RequestBody AvancementSaisie saisie) {
        stagiaires.declarerAvancement(id, saisie);
        return stagiaires.consulterStage(id);
    }

    @PostMapping("/{id}/stage/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    StageFiche deposerLivrable(@PathVariable Long id, @Valid @RequestBody LivrableSaisie saisie) {
        stagiaires.deposerLivrable(id, saisie);
        return stagiaires.consulterStage(id);
    }
}
