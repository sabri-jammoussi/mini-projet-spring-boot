package tn.iit.stages.presentation.ssr;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Spring Security traite lui-même l'envoi du formulaire et la déconnexion.
@Controller
class ConnexionController {

    @GetMapping("/connexion")
    String afficher() {
        return "connexion";
    }
}
