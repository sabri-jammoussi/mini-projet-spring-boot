package tn.iit.stages.presentation.ssr;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.stages.application.service.StatistiqueService;

@Controller
class TableauDeBordController {

    private final StatistiqueService statistiques;

    TableauDeBordController(StatistiqueService statistiques) {
        this.statistiques = statistiques;
    }

    @GetMapping("/")
    String accueil() {
        return "redirect:/admin";
    }

    @GetMapping("/admin")
    String afficher(Model modele) {
        modele.addAttribute("stats", statistiques.calculer());
        return "tableau-de-bord";
    }
}
