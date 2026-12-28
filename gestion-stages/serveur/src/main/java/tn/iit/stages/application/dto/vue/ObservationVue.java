package tn.iit.stages.application.dto.vue;

import java.time.LocalDateTime;

import tn.iit.stages.domaine.modele.Observation;
import tn.iit.stages.domaine.modele.TypeObservation;

public record ObservationVue(Long id, TypeObservation type, String libelle, String contenu, LocalDateTime redigeeLe) {

    static ObservationVue de(Observation observation) {
        return new ObservationVue(observation.getId(), observation.getType(), observation.getType().getLibelle(),
                observation.getContenu(), observation.getRedigeeLe());
    }
}
