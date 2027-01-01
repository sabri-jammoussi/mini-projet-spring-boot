package tn.iit.stages.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.saisie.EtudiantSaisie;
import tn.iit.stages.application.dto.vue.EtudiantVue;
import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EtudiantService {

    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final StageRepository stages;
    private final MotsDePasse motsDePasse;

    public EtudiantService(EtudiantRepository etudiants, EnseignantRepository enseignants, StageRepository stages,
                           MotsDePasse motsDePasse) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.stages = stages;
        this.motsDePasse = motsDePasse;
    }

    public List<EtudiantVue> lister() {
        return etudiants.findAllByOrderByNomAscPrenomAsc().stream().map(EtudiantVue::de).toList();
    }

    public List<EtudiantVue> listerSansStage() {
        return etudiants.findAllByOrderByNomAscPrenomAsc().stream()
                .filter(etudiant -> !stages.existsByEtudiantId(etudiant.getId()))
                .map(EtudiantVue::de)
                .toList();
    }

    public EtudiantVue consulter(Long id) {
        return EtudiantVue.de(trouver(id));
    }

    @Transactional
    public void creer(EtudiantSaisie saisie) {
        verifierUnicite(saisie, null);
        Etudiant etudiant = new Etudiant(saisie.matricule(), saisie.nom(), saisie.prenom(), saisie.email(), saisie.filiere());
        motsDePasse.attribuer(etudiant, saisie.motDePasse());
        etudiants.save(etudiant);
    }

    @Transactional
    public void modifier(Long id, EtudiantSaisie saisie) {
        verifierUnicite(saisie, id);
        Etudiant etudiant = trouver(id);
        etudiant.modifier(saisie.matricule(), saisie.nom(), saisie.prenom(), saisie.email(), saisie.filiere());
        motsDePasse.attribuer(etudiant, saisie.motDePasse());
    }

    @Transactional
    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        if (stages.existsByEtudiantId(id)) {
            throw new RegleMetierException("Suppression impossible : " + etudiant.getNomComplet() + " a un stage.");
        }
        etudiants.delete(etudiant);
    }

    @Transactional
    public void affecterEncadrant(Long etudiantId, Long enseignantId) {
        Enseignant enseignant = enseignants.findById(enseignantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable."));
        trouver(etudiantId).affecterA(enseignant);
    }

    private Etudiant trouver(Long id) {
        return etudiants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
    }

    private void verifierUnicite(EtudiantSaisie saisie, Long id) {
        etudiants.findByMatricule(saisie.matricule())
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new RegleMetierException("Ce matricule est déjà attribué.");
                });
        etudiants.findByEmailIgnoreCase(saisie.email())
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new RegleMetierException("Cet e-mail est déjà utilisé par un étudiant.");
                });
        // L'e-mail sert d'identifiant de connexion : il désigne une seule personne.
        if (enseignants.findByEmailIgnoreCase(saisie.email()).isPresent()) {
            throw new RegleMetierException("Cet e-mail est déjà utilisé par un enseignant.");
        }
    }
}
