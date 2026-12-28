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

import tn.iit.stages.application.dto.saisie.EntrepriseSaisie;
import tn.iit.stages.application.service.EntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
class EntrepriseController {

    private static final String LISTE = "redirect:/admin/entreprises";
    private static final String FORMULAIRE = "entreprises/formulaire";

    private final EntrepriseService entreprises;

    EntrepriseController(EntrepriseService entreprises) {
        this.entreprises = entreprises;
    }

    @GetMapping
    String lister(Model modele) {
        modele.addAttribute("entreprises", entreprises.lister());
        return "entreprises/liste";
    }

    @GetMapping("/nouveau")
    String saisir(Model modele) {
        modele.addAttribute("saisie", EntrepriseSaisie.vide());
        return FORMULAIRE;
    }

    @PostMapping
    String creer(@Valid @ModelAttribute("saisie") EntrepriseSaisie saisie, BindingResult erreurs, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> entreprises.creer(saisie))) {
            return FORMULAIRE;
        }
        flash.addFlashAttribute("succes", "Entreprise ajoutée.");
        return LISTE;
    }

    @GetMapping("/{id}")
    String editer(@PathVariable Long id, Model modele) {
        modele.addAttribute("id", id);
        modele.addAttribute("saisie", EntrepriseSaisie.depuis(entreprises.consulter(id)));
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    String modifier(@PathVariable Long id, @Valid @ModelAttribute("saisie") EntrepriseSaisie saisie, BindingResult erreurs,
                    Model modele, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> entreprises.modifier(id, saisie))) {
            modele.addAttribute("id", id);
            return FORMULAIRE;
        }
        flash.addFlashAttribute("succes", "Entreprise modifiée.");
        return LISTE;
    }

    @PostMapping("/{id}/suppression")
    String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        Soumission.avecMessage(flash, "Entreprise supprimée.", () -> entreprises.supprimer(id));
        return LISTE;
    }
}
