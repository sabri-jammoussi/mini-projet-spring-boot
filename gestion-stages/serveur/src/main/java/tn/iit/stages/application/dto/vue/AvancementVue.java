package tn.iit.stages.application.dto.vue;

import java.time.LocalDateTime;

import tn.iit.stages.domaine.modele.Avancement;

public record AvancementVue(Long id, int pourcentage, String travaux, LocalDateTime declareLe) {

    static AvancementVue de(Avancement avancement) {
        return new AvancementVue(avancement.getId(), avancement.getPourcentage(), avancement.getTravaux(),
                avancement.getDeclareLe());
    }
}
