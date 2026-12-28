package tn.iit.stages.application.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.application.dto.vue.Repartition;
import tn.iit.stages.application.dto.vue.Statistiques;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.StatutStage;
import tn.iit.stages.domaine.modele.TypeEtape;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StatistiqueService {

    private final StageRepository stages;
    private final EtudiantRepository etudiants;

    public StatistiqueService(StageRepository stages, EtudiantRepository etudiants) {
        this.stages = stages;
        this.etudiants = etudiants;
    }

    public Statistiques calculer() {
        List<Stage> tous = stages.findAllByOrderByDateDebutDesc();
        int moyenne = (int) Math.round(tous.stream().mapToInt(Stage::getPourcentage).average().orElse(0));
        return new Statistiques(tous.size(), moyenne, etudiants.count() - tous.size(),
                etudiants.countByEncadrantIsNull(), parStatut(tous), parEtape(tous), parEntreprise(tous));
    }

    private List<Repartition> parStatut(List<Stage> tous) {
        LocalDate aujourdhui = LocalDate.now();
        return Arrays.stream(StatutStage.values())
                .map(statut -> new Repartition(statut.getLibelle(),
                        tous.stream().filter(stage -> stage.statutAu(aujourdhui) == statut).count()))
                .toList();
    }

    private List<Repartition> parEtape(List<Stage> tous) {
        return Arrays.stream(TypeEtape.values())
                .map(type -> new Repartition(type.getLibelle(), tous.stream()
                        .flatMap(stage -> stage.getEtapes().stream())
                        .filter(etape -> etape.getType() == type && etape.estValidee())
                        .count()))
                .toList();
    }

    private List<Repartition> parEntreprise(List<Stage> tous) {
        return tous.stream()
                .collect(Collectors.groupingBy(stage -> stage.getEntreprise().getRaisonSociale(),
                        Collectors.counting()))
                .entrySet().stream()
                .map(entree -> new Repartition(entree.getKey(), entree.getValue()))
                .sorted(Comparator.comparingLong(Repartition::nombre).reversed()
                        .thenComparing(Repartition::libelle))
                .toList();
    }
}
