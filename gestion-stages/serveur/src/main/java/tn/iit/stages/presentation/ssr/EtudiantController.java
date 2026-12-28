package tn.iit.stages.presentation.ssr;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import tn.iit.stages.application.dto.saisie.EtudiantSaisie;
import tn.iit.stages.application.service.EtudiantService;

@Controller
@RequestMapping("/admin/etudiants")
class EtudiantController {

    private static final String LISTE = "redirect:/admin/etudiants";
    private static final String FORMULAIRE = "etudiants/formulaire";

    private final EtudiantService etudiants;

    EtudiantController(EtudiantService etudiants) {
        this.etudiants = etudiants;
    }

    @GetMapping
    String lister(Model modele) {
        modele.addAttribute("etudiants", etudiants.lister());
        return "etudiants/liste";
    }

    @GetMapping("/nouveau")
    String saisir(Model modele) {
        modele.addAttribute("saisie", EtudiantSaisie.vide());
        return FORMULAIRE;
    }

    @PostMapping
    String creer(@Valid @ModelAttribute("saisie") EtudiantSaisie saisie, BindingResult erreurs, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> etudiants.creer(saisie))) {
            return FORMULAIRE;
        }
        flash.addFlashAttribute("succes", "Étudiant ajouté.");
        return LISTE;
    }

    @GetMapping("/{id}")
    String editer(@PathVariable Long id, Model modele) {
        modele.addAttribute("id", id);
        modele.addAttribute("saisie", EtudiantSaisie.depuis(etudiants.consulter(id)));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    String modifier(@PathVariable Long id, @Valid @ModelAttribute("saisie") EtudiantSaisie saisie, BindingResult erreurs,
                    Model modele, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> etudiants.modifier(id, saisie))) {
            modele.addAttribute("id", id);
            return FORMULAIRE;
        }
        flash.addFlashAttribute("succes", "Étudiant modifié.");
        return LISTE;
    }

    @PostMapping("/{id}/suppression")
    String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        Soumission.avecMessage(flash, "Étudiant supprimé.", () -> etudiants.supprimer(id));
        return LISTE;
    }
}
