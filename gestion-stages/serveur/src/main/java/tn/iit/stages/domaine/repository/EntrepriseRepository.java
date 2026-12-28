package tn.iit.stages.domaine.repository;

import java.util.List;
import java.util.Optional;

import tn.iit.stages.domaine.modele.Entreprise;

public interface EntrepriseRepository {

    Entreprise save(Entreprise entreprise);

    void delete(Entreprise entreprise);

    Optional<Entreprise> findById(Long id);

    Optional<Entreprise> findByRaisonSociale(String raisonSociale);

    List<Entreprise> findAllByOrderByRaisonSocialeAsc();
}
