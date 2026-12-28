package tn.iit.stages.presentation.ssr;

import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.stages.domaine.exception.RegleMetierException;

final class Soumission {

    private Soumission() {
    }

    // Une règle métier violée s'affiche dans le formulaire comme une erreur de saisie.
    static boolean reussie(BindingResult erreurs, Runnable action) {
        if (erreurs.hasErrors()) {
            return false;
        }
        try {
            action.run();
            return true;
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return false;
        }
    }

    static void avecMessage(RedirectAttributes flash, String succes, Runnable action) {
        try {
            action.run();
            flash.addFlashAttribute("succes", succes);
        } catch (RegleMetierException e) {
            flash.addFlashAttribute("echec", e.getMessage());
        }
    }
}
