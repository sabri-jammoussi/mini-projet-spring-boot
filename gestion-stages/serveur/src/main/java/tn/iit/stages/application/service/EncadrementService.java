package tn.iit.stages.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.saisie.ObservationSaisie;
import tn.iit.stages.application.dto.saisie.ReunionSaisie;
import tn.iit.stages.application.dto.vue.EtudiantEncadre;
import tn.iit.stages.application.dto.vue.StageFiche;
import tn.iit.stages.application.dto.vue.StageResume;
import tn.iit.stages.domaine.exception.RessourceIntrouvableException;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.TypeEtape;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EncadrementService {

    private final StageRepository stages;
    private final EtudiantRepository etudiants;

    public EncadrementService(StageRepository stages, EtudiantRepository etudiants) {
        this.stages = stages;
        this.etudiants = etudiants;
    }

    public List<EtudiantEncadre> listerEtudiants(Long enseignantId) {
        Map<Long, Stage> stageParEtudiant = stages.findByEtudiantEncadrantId(enseignantId).stream()
                .collect(Collectors.toMap(stage -> stage.getEtudiant().getId(), Function.identity()));
        return etudiants.findByEncadrantIdOrderByNomAscPrenomAsc(enseignantId).stream()
                .map(etudiant -> {
                    Stage stage = stageParEtudiant.get(etudiant.getId());
                    return new EtudiantEncadre(etudiant.getId(), etudiant.getMatricule(), etudiant.getNomComplet(),
                            etudiant.getFiliere(), stage == null ? null : StageResume.de(stage));
                })
                .toList();
    }

    public StageFiche consulterStage(Long enseignantId, Long stageId) {
        return StageFiche.de(trouver(enseignantId, stageId));
    }

    @Transactional
    public void planifierReunion(Long enseignantId, Long stageId, ReunionSaisie saisie) {
        trouver(enseignantId, stageId)
                .planifierReunion(saisie.dateHeure(), saisie.objet(), saisie.lieu(), saisie.compteRendu());
    }

    @Transactional
    public void modifierReunion(Long enseignantId, Long stageId, Long reunionId, ReunionSaisie saisie) {
        trouver(enseignantId, stageId)
                .modifierReunion(reunionId, saisie.dateHeure(), saisie.objet(), saisie.lieu(), saisie.compteRendu());
    }

    @Transactional
    public void annulerReunion(Long enseignantId, Long stageId, Long reunionId) {
        trouver(enseignantId, stageId).annulerReunion(reunionId);
    }

    @Transactional
    public void ajouterObservation(Long enseignantId, Long stageId, ObservationSaisie saisie) {
        trouver(enseignantId, stageId).ajouterObservation(saisie.type(), saisie.contenu(), LocalDateTime.now());
    }

    @Transactional
    public void validerEtape(Long enseignantId, Long stageId, TypeEtape etape) {
        trouver(enseignantId, stageId).validerEtape(etape, LocalDate.now());
    }

    // Un enseignant n'accède qu'aux stages de ses propres étudiants.
    private Stage trouver(Long enseignantId, Long stageId) {
        return stages.findByIdAndEtudiantEncadrantId(stageId, enseignantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun stage de ce numéro parmi vos étudiants."));
    }
}
