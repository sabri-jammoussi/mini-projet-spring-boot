package tn.iit.stages.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.vue.CompteVue;
import tn.iit.stages.application.dto.vue.CompteVue.Profil;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;

@Service
@Transactional(readOnly = true)
public class CompteService {

    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;

    public CompteService(EnseignantRepository enseignants, EtudiantRepository etudiants) {
        this.enseignants = enseignants;
        this.etudiants = etudiants;
    }

    public CompteVue consulter(String email) {
        return enseignants.findByEmailIgnoreCase(email).map(personne -> CompteVue.de(Profil.ENSEIGNANT, personne))
                .or(() -> etudiants.findByEmailIgnoreCase(email).map(personne -> CompteVue.de(Profil.ETUDIANT, personne)))
                .orElseThrow(() -> new RessourceIntrouvableException("Compte introuvable."));
    }
}
