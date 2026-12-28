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

import tn.iit.stages.application.dto.saisie.EnseignantSaisie;
import tn.iit.stages.application.service.EnseignantService;

@Controller
@RequestMapping("/admin/enseignants")
class EnseignantController {

    private static final String LISTE = "redirect:/admin/enseignants";
    private static final String FORMULAIRE = "enseignants/formulaire";

    private final EnseignantService enseignants;

    EnseignantController(EnseignantService enseignants) {
        this.enseignants = enseignants;
    }

    @GetMapping
    String lister(Model modele) {
        modele.addAttribute("enseignants", enseignants.lister());
        return "enseignants/liste";
    }

    @GetMapping("/nouveau")
    String saisir(Model modele) {
        modele.addAttribute("saisie", EnseignantSaisie.vide());
        return FORMULAIRE;
    }

    @PostMapping
    String creer(@Valid @ModelAttribute("saisie") EnseignantSaisie saisie, BindingResult erreurs, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> enseignants.creer(saisie))) {
            return FORMULAIRE;
        }
        flash.addFlashAttribute("succes", "Enseignant ajouté.");
        return LISTE;
    }

    @GetMapping("/{id}")
    String editer(@PathVariable Long id, Model modele) {
        modele.addAttribute("id", id);
        modele.addAttribute("saisie", EnseignantSaisie.depuis(enseignants.consulter(id)));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    String modifier(@PathVariable Long id, @Valid @ModelAttribute("saisie") EnseignantSaisie saisie, BindingResult erreurs,
                    Model modele, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> enseignants.modifier(id, saisie))) {
            modele.addAttribute("id", id);
            return FORMULAIRE;
        }
        flash.addFlashAttribute("succes", "Enseignant modifié.");
        return LISTE;
    }

    @PostMapping("/{id}/suppression")
    String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        Soumission.avecMessage(flash, "Enseignant supprimé.", () -> enseignants.supprimer(id));
        return LISTE;
    }
}
