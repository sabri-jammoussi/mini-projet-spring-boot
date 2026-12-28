package tn.iit.stages.application.dto.vue;

import java.time.LocalDateTime;

import tn.iit.stages.domaine.modele.Livrable;

public record LivrableVue(Long id, String titre, String description, String lien, LocalDateTime deposeLe) {

    static LivrableVue de(Livrable livrable) {
        return new LivrableVue(livrable.getId(), livrable.getTitre(), livrable.getDescription(), livrable.getLien(),
                livrable.getDeposeLe());
    }
}
