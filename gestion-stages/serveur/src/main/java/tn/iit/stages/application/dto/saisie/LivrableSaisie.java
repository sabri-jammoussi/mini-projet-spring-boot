package tn.iit.stages.application.dto.saisie;

import org.springframework.util.StringUtils;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LivrableSaisie(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @Size(max = 500) @Pattern(regexp = "https?://\\S+", message = "doit commencer par http:// ou https://") String lien) {

    public LivrableSaisie {
        description = StringUtils.hasText(description) ? description.strip() : null;
        lien = StringUtils.hasText(lien) ? lien.strip() : null;
    }
}
