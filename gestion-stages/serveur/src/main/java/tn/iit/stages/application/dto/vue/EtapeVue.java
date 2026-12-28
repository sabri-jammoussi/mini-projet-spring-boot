package tn.iit.stages.application.dto.vue;

import java.time.LocalDate;

import tn.iit.stages.domaine.modele.Etape;
import tn.iit.stages.domaine.modele.TypeEtape;

public record EtapeVue(TypeEtape type, String libelle, boolean validee, LocalDate dateValidation) {

    static EtapeVue de(Etape etape) {
        return new EtapeVue(etape.getType(), etape.getType().getLibelle(), etape.estValidee(),
                etape.getDateValidation());
    }
}
