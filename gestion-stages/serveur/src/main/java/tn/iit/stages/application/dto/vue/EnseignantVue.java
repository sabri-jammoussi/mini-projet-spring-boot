package tn.iit.stages.application.dto.vue;

import tn.iit.stages.domaine.modele.Enseignant;

public record EnseignantVue(Long id, String nom, String prenom, String nomComplet, String email, String specialite) {

    public static EnseignantVue de(Enseignant enseignant) {
        return new EnseignantVue(enseignant.getId(), enseignant.getNom(), enseignant.getPrenom(),
                enseignant.getNomComplet(), enseignant.getEmail(), enseignant.getSpecialite());
    }
}
