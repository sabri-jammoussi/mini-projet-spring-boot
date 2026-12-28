package tn.iit.stages.application.dto.vue;

import tn.iit.stages.domaine.modele.Etudiant;

public record EtudiantVue(Long id, String matricule, String nom, String prenom, String nomComplet, String email,
                          String filiere, EnseignantVue encadrant) {

    public static EtudiantVue de(Etudiant etudiant) {
        return new EtudiantVue(etudiant.getId(), etudiant.getMatricule(), etudiant.getNom(), etudiant.getPrenom(),
                etudiant.getNomComplet(), etudiant.getEmail(), etudiant.getFiliere(),
                etudiant.getEncadrant() == null ? null : EnseignantVue.de(etudiant.getEncadrant()));
    }
}
