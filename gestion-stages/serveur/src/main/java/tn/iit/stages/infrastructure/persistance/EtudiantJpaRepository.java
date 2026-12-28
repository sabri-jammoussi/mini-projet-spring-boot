package tn.iit.stages.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.repository.EtudiantRepository;

interface EtudiantJpaRepository extends JpaRepository<Etudiant, Long>, EtudiantRepository {
}
