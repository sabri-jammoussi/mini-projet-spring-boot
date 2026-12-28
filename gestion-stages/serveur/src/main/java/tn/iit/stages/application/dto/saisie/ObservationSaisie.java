package tn.iit.stages.application.dto.saisie;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.stages.domaine.modele.TypeObservation;

public record ObservationSaisie(
        @NotNull TypeObservation type,
        @NotBlank @Size(max = 1000) String contenu) {
}
