package tn.iit.stages.presentation.api;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.application.dto.vue.CompteVue;
import tn.iit.stages.application.service.CompteService;

// Spring Security traite lui-même /api/connexion et /api/deconnexion.
@RestController
class SessionRestController {

    private final CompteService comptes;

    SessionRestController(CompteService comptes) {
        this.comptes = comptes;
    }

    @GetMapping("/api/session")
    CompteVue consulter(Principal utilisateur) {
        return comptes.consulter(utilisateur.getName());
    }
}
