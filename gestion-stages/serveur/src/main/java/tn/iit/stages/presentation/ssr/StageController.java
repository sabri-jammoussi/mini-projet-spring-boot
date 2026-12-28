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

import tn.iit.stages.application.dto.saisie.StageSaisie;
import tn.iit.stages.application.service.EntrepriseService;
import tn.iit.stages.application.service.EtudiantService;
import tn.iit.stages.application.service.StageService;

@Controller
@RequestMapping("/admin/stages")
class StageController {

    private static final String LISTE = "redirect:/admin/stages";

    private final StageService stages;
    private final EtudiantService etudiants;
    private final EntrepriseService entreprises;

    StageController(StageService stages, EtudiantService etudiants, EntrepriseService entreprises) {
        this.stages = stages;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
    }

    @GetMapping
    String lister(Model modele) {
        modele.addAttribute("stages", stages.lister());
        return "stages/liste";
    }

    @GetMapping("/{id}")
    String consulter(@PathVariable Long id, Model modele) {
        modele.addAttribute("stage", stages.consulter(id));
        return "stages/fiche";
    }

    @GetMapping("/nouveau")
    String saisir(Model modele) {
        modele.addAttribute("saisie", StageSaisie.vide());
        return formulaireCreation(modele);
    }

    @PostMapping
    String creer(@Valid @ModelAttribute("saisie") StageSaisie saisie, BindingResult erreurs, Model modele,
                 RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> stages.creer(saisie))) {
            return formulaireCreation(modele);
        }
        flash.addFlashAttribute("succes", "Stage enregistré.");
        return LISTE;
    }

    @GetMapping("/{id}/modification")
    String editer(@PathVariable Long id, Model modele) {
        modele.addAttribute("saisie", StageSaisie.depuis(stages.consulter(id)));
        return formulaireModification(id, modele);
    }

    @PostMapping("/{id}")
    String modifier(@PathVariable Long id, @Valid @ModelAttribute("saisie") StageSaisie saisie, BindingResult erreurs,
                    Model modele, RedirectAttributes flash) {
        if (!Soumission.reussie(erreurs, () -> stages.modifier(id, saisie))) {
            return formulaireModification(id, modele);
        }
        flash.addFlashAttribute("succes", "Stage modifié.");
        return LISTE + "/" + id;
    }

    @PostMapping("/{id}/suppression")
    String supprimer(@PathVariable Long id, RedirectAttributes flash) {
        Soumission.avecMessage(flash, "Stage supprimé.", () -> stages.supprimer(id));
        return LISTE;
    }

    private String formulaireCreation(Model modele) {
        modele.addAttribute("etudiants", etudiants.listerSansStage());
        modele.addAttribute("entreprises", entreprises.lister());
        return "stages/formulaire";
    }

    private String formulaireModification(Long id, Model modele) {
        modele.addAttribute("id", id);
        modele.addAttribute("etudiant", stages.consulter(id).etudiant());
        modele.addAttribute("entreprises", entreprises.lister());
        return "stages/formulaire";
    }
}
