package tn.iit.stages.application.dto.saisie;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvancementSaisie(
        @NotNull @Min(0) @Max(100) Integer pourcentage,
        @NotBlank @Size(max = 1000) String travaux) {
}
