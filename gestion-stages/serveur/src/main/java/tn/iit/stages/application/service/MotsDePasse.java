package tn.iit.stages.application.service;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.modele.Personne;

@Component
class MotsDePasse {

    // Au-delà, BCrypt refuse le mot de passe.
    private static final int OCTETS_MAXIMUM = 72;

    private final PasswordEncoder encodeur;

    MotsDePasse(PasswordEncoder encodeur) {
        this.encodeur = encodeur;
    }

    // Une saisie vide laisse le mot de passe actuel.
    void attribuer(Personne personne, String motDePasse) {
        if (motDePasse == null || motDePasse.isEmpty()) {
            return;
        }
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > OCTETS_MAXIMUM) {
            throw new RegleMetierException("Ce mot de passe est trop long.");
        }
        personne.definirMotDePasse(encodeur.encode(motDePasse));
    }
}
