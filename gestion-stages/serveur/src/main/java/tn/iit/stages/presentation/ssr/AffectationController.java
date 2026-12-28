package tn.iit.stages.presentation.ssr;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.stages.application.service.EnseignantService;
import tn.iit.stages.application.service.EtudiantService;

@Controller
@RequestMapping("/admin/affectations")
class AffectationController {

    private final EtudiantService etudiants;
    private final EnseignantService enseignants;

    AffectationController(EtudiantService etudiants, EnseignantService enseignants) {
        this.etudiants = etudiants;
        this.enseignants = enseignants;
    }

    @GetMapping
    String lister(Model modele) {
        modele.addAttribute("etudiants", etudiants.lister());
        modele.addAttribute("enseignants", enseignants.lister());
        return "affectations";
    }

    @PostMapping
    String affecter(@RequestParam Long etudiantId, @RequestParam Long enseignantId, RedirectAttributes flash) {
        Soumission.avecMessage(flash, "Encadrant affecté.",
                () -> etudiants.affecterEncadrant(etudiantId, enseignantId));
        return "redirect:/admin/affectations";
    }
}
