package tn.iit.stages.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.saisie.EntrepriseSaisie;
import tn.iit.stages.application.dto.vue.EntrepriseVue;
import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.repository.EntrepriseRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EntrepriseService {

    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    public EntrepriseService(EntrepriseRepository entreprises, StageRepository stages) {
        this.entreprises = entreprises;
        this.stages = stages;
    }

    public List<EntrepriseVue> lister() {
        return entreprises.findAllByOrderByRaisonSocialeAsc().stream().map(EntrepriseVue::de).toList();
    }

    public EntrepriseVue consulter(Long id) {
        return EntrepriseVue.de(trouver(id));
    }

    @Transactional
    public void creer(EntrepriseSaisie saisie) {
        verifierUnicite(saisie, null);
        entreprises.save(new Entreprise(saisie.raisonSociale(), saisie.secteur(), saisie.ville(), saisie.email()));
    }

    @Transactional
    public void modifier(Long id, EntrepriseSaisie saisie) {
        verifierUnicite(saisie, id);
        trouver(id).modifier(saisie.raisonSociale(), saisie.secteur(), saisie.ville(), saisie.email());
    }

    @Transactional
    public void supprimer(Long id) {
        Entreprise entreprise = trouver(id);
        if (stages.existsByEntrepriseId(id)) {
            throw new RegleMetierException(
                    "Suppression impossible : " + entreprise.getRaisonSociale() + " accueille des stages.");
        }
        entreprises.delete(entreprise);
    }

    private Entreprise trouver(Long id) {
        return entreprises.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable."));
    }

    private void verifierUnicite(EntrepriseSaisie saisie, Long id) {
        entreprises.findByRaisonSociale(saisie.raisonSociale())
                .filter(existante -> !existante.getId().equals(id))
                .ifPresent(existante -> {
                    throw new RegleMetierException("Cette entreprise est déjà enregistrée.");
                });
    }
}
