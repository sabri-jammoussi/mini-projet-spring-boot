package tn.iit.stages.application.dto.saisie;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.stages.application.dto.vue.EtudiantVue;

public record EtudiantSaisie(
        @NotBlank @Size(max = 30) String matricule,
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 100) String prenom,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 100) String filiere,
        @Pattern(regexp = "|.{8,}", message = "Choisissez au moins 8 caractères.") String motDePasse) {

    public static EtudiantSaisie vide() {
        return new EtudiantSaisie(null, null, null, null, null, null);
    }

    public static EtudiantSaisie depuis(EtudiantVue vue) {
        return new EtudiantSaisie(vue.matricule(), vue.nom(), vue.prenom(), vue.email(), vue.filiere(), null);
    }
}
