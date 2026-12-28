package tn.iit.stages.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.repository.EntrepriseRepository;

interface EntrepriseJpaRepository extends JpaRepository<Entreprise, Long>, EntrepriseRepository {
}
