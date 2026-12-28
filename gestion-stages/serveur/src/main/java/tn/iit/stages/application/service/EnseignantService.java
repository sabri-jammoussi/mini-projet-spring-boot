package tn.iit.stages.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.saisie.EnseignantSaisie;
import tn.iit.stages.application.dto.vue.EnseignantVue;
import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;

@Service
@Transactional(readOnly = true)
public class EnseignantService {

    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;

    public EnseignantService(EnseignantRepository enseignants, EtudiantRepository etudiants) {
        this.enseignants = enseignants;
        this.etudiants = etudiants;
    }

    public List<EnseignantVue> lister() {
        return enseignants.findAllByOrderByNomAscPrenomAsc().stream().map(EnseignantVue::de).toList();
    }

    public List<EnseignantVue> rechercher(String recherche) {
        return enseignants.findAllByOrderByNomAscPrenomAsc().stream()
                .filter(enseignant -> enseignant.correspondA(recherche))
                .map(EnseignantVue::de)
                .toList();
    }

    public EnseignantVue consulter(Long id) {
        return EnseignantVue.de(trouver(id));
    }

    @Transactional
    public void creer(EnseignantSaisie saisie) {
        verifierUnicite(saisie, null);
        enseignants.save(new Enseignant(saisie.nom(), saisie.prenom(), saisie.email(), saisie.specialite()));
    }

    @Transactional
    public void modifier(Long id, EnseignantSaisie saisie) {
        verifierUnicite(saisie, id);
        trouver(id).modifier(saisie.nom(), saisie.prenom(), saisie.email(), saisie.specialite());
    }

    @Transactional
    public void supprimer(Long id) {
        Enseignant enseignant = trouver(id);
        if (etudiants.existsByEncadrantId(id)) {
            throw new RegleMetierException(
                    "Suppression impossible : " + enseignant.getNomComplet() + " encadre des étudiants.");
        }
        enseignants.delete(enseignant);
    }

    private Enseignant trouver(Long id) {
        return enseignants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable."));
    }

    private void verifierUnicite(EnseignantSaisie saisie, Long id) {
        enseignants.findByEmail(saisie.email())
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new RegleMetierException("Cet e-mail est déjà utilisé par un enseignant.");
                });
    }
}
