package tn.iit.stages.application.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.saisie.AvancementSaisie;
import tn.iit.stages.application.dto.saisie.LivrableSaisie;
import tn.iit.stages.application.dto.vue.StageFiche;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StagiaireService {

    private final StageRepository stages;

    public StagiaireService(StageRepository stages) {
        this.stages = stages;
    }

    public StageFiche consulterStage(Long etudiantId) {
        return StageFiche.de(trouver(etudiantId));
    }

    @Transactional
    public void declarerAvancement(Long etudiantId, AvancementSaisie saisie) {
        trouver(etudiantId).declarerAvancement(saisie.pourcentage(), saisie.travaux(), LocalDateTime.now());
    }

    @Transactional
    public void deposerLivrable(Long etudiantId, LivrableSaisie saisie) {
        trouver(etudiantId)
                .deposerLivrable(saisie.titre(), saisie.description(), saisie.lien(), LocalDateTime.now());
    }

    private Stage trouver(Long etudiantId) {
        return stages.findByEtudiantId(etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun stage n'est encore enregistré."));
    }
}
