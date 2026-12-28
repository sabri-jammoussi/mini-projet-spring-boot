package tn.iit.stages.presentation.ssr;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;

import tn.iit.stages.domaine.exception.RessourceIntrouvableException;

@ControllerAdvice(basePackageClasses = SsrAdvice.class)
class SsrAdvice {

    private final String clientUrl;

    SsrAdvice(@Value("${app.client-url}") String clientUrl) {
        this.clientUrl = clientUrl;
    }

    @ModelAttribute("clientUrl")
    String clientUrl() {
        return clientUrl;
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String introuvable(RessourceIntrouvableException e, Model modele) {
        modele.addAttribute("status", HttpStatus.NOT_FOUND.value());
        modele.addAttribute("detail", e.getMessage());
        return "error";
    }
}
