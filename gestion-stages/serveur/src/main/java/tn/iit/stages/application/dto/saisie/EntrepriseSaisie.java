package tn.iit.stages.application.dto.saisie;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.stages.application.dto.vue.EntrepriseVue;

public record EntrepriseSaisie(
        @NotBlank @Size(max = 150) String raisonSociale,
        @NotBlank @Size(max = 100) String secteur,
        @NotBlank @Size(max = 100) String ville,
        @NotBlank @Email @Size(max = 150) String email) {

    public static EntrepriseSaisie vide() {
        return new EntrepriseSaisie(null, null, null, null);
    }

    public static EntrepriseSaisie depuis(EntrepriseVue vue) {
        return new EntrepriseSaisie(vue.raisonSociale(), vue.secteur(), vue.ville(), vue.email());
    }
}
