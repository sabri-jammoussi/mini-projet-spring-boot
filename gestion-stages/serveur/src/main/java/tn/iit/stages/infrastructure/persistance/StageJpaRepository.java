package tn.iit.stages.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.repository.StageRepository;

interface StageJpaRepository extends JpaRepository<Stage, Long>, StageRepository {
}
