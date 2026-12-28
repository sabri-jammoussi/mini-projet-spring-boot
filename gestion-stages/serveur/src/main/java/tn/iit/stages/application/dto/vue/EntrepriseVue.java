package tn.iit.stages.application.dto.vue;

import tn.iit.stages.domaine.modele.Entreprise;

public record EntrepriseVue(Long id, String raisonSociale, String secteur, String ville, String email) {

    public static EntrepriseVue de(Entreprise entreprise) {
        return new EntrepriseVue(entreprise.getId(), entreprise.getRaisonSociale(), entreprise.getSecteur(),
                entreprise.getVille(), entreprise.getEmail());
    }
}
