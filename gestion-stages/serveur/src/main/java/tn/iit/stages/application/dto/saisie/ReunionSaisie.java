package tn.iit.stages.application.dto.saisie;

import java.time.LocalDateTime;

import org.springframework.util.StringUtils;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReunionSaisie(
        @NotNull LocalDateTime dateHeure,
        @NotBlank @Size(max = 200) String objet,
        @NotBlank @Size(max = 150) String lieu,
        @Size(max = 1000) String compteRendu) {

    public ReunionSaisie {
        compteRendu = StringUtils.hasText(compteRendu) ? compteRendu.strip() : null;
    }
}
