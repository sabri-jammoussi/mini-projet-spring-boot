package tn.iit.stages.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.saisie.StageSaisie;
import tn.iit.stages.application.dto.vue.StageFiche;
import tn.iit.stages.application.dto.vue.StageResume;
import tn.iit.stages.domaine.exception.RegleMetierException;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.repository.EntrepriseRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StageService {

    private final StageRepository stages;
    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;

    public StageService(StageRepository stages, EtudiantRepository etudiants, EntrepriseRepository entreprises) {
        this.stages = stages;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
    }

    public List<StageResume> lister() {
        return stages.findAllByOrderByDateDebutDesc().stream().map(StageResume::de).toList();
    }

    public StageFiche consulter(Long id) {
        return StageFiche.de(trouver(id));
    }

    @Transactional
    public void creer(StageSaisie saisie) {
        if (stages.existsByEtudiantId(saisie.etudiantId())) {
            throw new RegleMetierException("Cet étudiant a déjà un stage.");
        }
        Etudiant etudiant = etudiants.findById(saisie.etudiantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
        stages.save(new Stage(etudiant, trouverEntreprise(saisie.entrepriseId()), saisie.sujet(),
                saisie.dateDebut(), saisie.dateFin()));
    }

    @Transactional
    public void modifier(Long id, StageSaisie saisie) {
        trouver(id).modifier(trouverEntreprise(saisie.entrepriseId()), saisie.sujet(), saisie.dateDebut(),
                saisie.dateFin());
    }

    @Transactional
    public void supprimer(Long id) {
        stages.delete(trouver(id));
    }

    private Stage trouver(Long id) {
        return stages.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable."));
    }

    private Entreprise trouverEntreprise(Long id) {
        return entreprises.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable."));
    }
}
