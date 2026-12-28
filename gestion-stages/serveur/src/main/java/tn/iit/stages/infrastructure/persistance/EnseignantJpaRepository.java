package tn.iit.stages.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.repository.EnseignantRepository;

interface EnseignantJpaRepository extends JpaRepository<Enseignant, Long>, EnseignantRepository {
}
