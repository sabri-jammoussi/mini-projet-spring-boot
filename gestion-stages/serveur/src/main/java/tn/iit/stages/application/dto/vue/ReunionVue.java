package tn.iit.stages.application.dto.vue;

import java.time.LocalDateTime;

import tn.iit.stages.domaine.modele.Reunion;

public record ReunionVue(Long id, LocalDateTime dateHeure, String objet, String lieu, String compteRendu) {

    static ReunionVue de(Reunion reunion) {
        return new ReunionVue(reunion.getId(), reunion.getDateHeure(), reunion.getObjet(), reunion.getLieu(),
                reunion.getCompteRendu());
    }
}
