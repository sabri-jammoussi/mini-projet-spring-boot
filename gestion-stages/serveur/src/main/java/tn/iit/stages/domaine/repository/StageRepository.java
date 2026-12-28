package tn.iit.stages.domaine.repository;

import java.util.List;
import java.util.Optional;

import tn.iit.stages.domaine.modele.Stage;

public interface StageRepository {

    Stage save(Stage stage);

    void delete(Stage stage);

    Optional<Stage> findById(Long id);

    Optional<Stage> findByEtudiantId(Long etudiantId);

    Optional<Stage> findByIdAndEtudiantEncadrantId(Long id, Long encadrantId);

    List<Stage> findAllByOrderByDateDebutDesc();

    List<Stage> findByEtudiantEncadrantId(Long encadrantId);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);
}
