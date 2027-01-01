package tn.iit.stages.application.dto.vue;

import tn.iit.stages.domaine.modele.Personne;

public record CompteVue(Profil profil, Long id, String nomComplet) {

    public enum Profil {
        ENSEIGNANT, ETUDIANT
    }

    public static CompteVue de(Profil profil, Personne personne) {
        return new CompteVue(profil, personne.getId(), personne.getNomComplet());
    }
}
