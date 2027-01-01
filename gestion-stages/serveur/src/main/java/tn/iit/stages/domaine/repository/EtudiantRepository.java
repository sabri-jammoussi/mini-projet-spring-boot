package tn.iit.stages.domaine.repository;

import java.util.List;
import java.util.Optional;

import tn.iit.stages.domaine.modele.Etudiant;

public interface EtudiantRepository {

    Etudiant save(Etudiant etudiant);

    void delete(Etudiant etudiant);

    Optional<Etudiant> findById(Long id);

    Optional<Etudiant> findByEmailIgnoreCase(String email);

    Optional<Etudiant> findByMatricule(String matricule);

    List<Etudiant> findAllByOrderByNomAscPrenomAsc();

    List<Etudiant> findByEncadrantIdOrderByNomAscPrenomAsc(Long encadrantId);

    boolean existsByEncadrantId(Long encadrantId);

    long count();

    long countByEncadrantIsNull();
}
