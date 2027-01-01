package tn.iit.stages.domaine.repository;

import java.util.List;
import java.util.Optional;

import tn.iit.stages.domaine.modele.Enseignant;

public interface EnseignantRepository {

    Enseignant save(Enseignant enseignant);

    void delete(Enseignant enseignant);

    Optional<Enseignant> findById(Long id);

    Optional<Enseignant> findByEmailIgnoreCase(String email);

    List<Enseignant> findAllByOrderByNomAscPrenomAsc();
}
