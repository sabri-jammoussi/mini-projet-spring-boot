package tn.iit.stages.application.dto.saisie;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.stages.application.dto.vue.StageFiche;

public record StageSaisie(
        @NotNull Long etudiantId,
        @NotNull Long entrepriseId,
        @NotBlank @Size(max = 250) String sujet,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {

    public static StageSaisie vide() {
        return new StageSaisie(null, null, null, null, null);
    }

    public static StageSaisie depuis(StageFiche fiche) {
        return new StageSaisie(fiche.etudiant().id(), fiche.entreprise().id(), fiche.sujet(),
                fiche.dateDebut(), fiche.dateFin());
    }
}
