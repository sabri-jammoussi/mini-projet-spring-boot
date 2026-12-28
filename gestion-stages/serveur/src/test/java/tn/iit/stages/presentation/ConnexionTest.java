package tn.iit.stages.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.FormLoginRequestBuilder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.domaine.repository.EntrepriseRepository;

// Compte propre aux tests, sans rapport avec celui de application.yml.
@SpringBootTest(properties = {"app.demo=false", "app.admin.email=admin@test.example",
        "app.admin.password-hash=$2a$10$Uw.6YAfyhckA/EQBCl00zOhwdHQaH5UaJUtEN5pYyAsPr1rbrESTC"})
@AutoConfigureMockMvc
@Transactional
class ConnexionTest {

    @Autowired
    private MockMvc navigateur;
    @Autowired
    private EntrepriseRepository entreprises;

    @Test
    void unVisiteurEstRenvoyeVersLaConnexion() throws Exception {
        for (String page : new String[] {"/admin", "/admin/etudiants", "/admin/stages/nouveau"}) {
            navigateur.perform(get(page)).andExpect(redirectedUrl("/connexion"));
        }
        navigateur.perform(get("/connexion"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Se connecter")));
    }

    @Test
    void unVisiteurNeModifieRien() throws Exception {
        navigateur.perform(post("/admin/entreprises").with(csrf()).param("raisonSociale", "Intruse")
                        .param("secteur", "IT").param("ville", "Sfax").param("email", "a@test.example"))
                .andExpect(redirectedUrl("/connexion"));

        assertThat(entreprises.findByRaisonSociale("Intruse")).isEmpty();
    }

    @Test
    void lAdministrateurSeConnecte() throws Exception {
        navigateur.perform(connexion("admin@test.example", "mot-de-passe-de-test"))
                .andExpect(redirectedUrl("/admin"))
                .andExpect(authenticated().withRoles("ADMIN"));
    }

    @Test
    void unMauvaisMotDePasseEstRefuse() throws Exception {
        navigateur.perform(connexion("admin@test.example", "autre"))
                .andExpect(redirectedUrl("/connexion?error"))
                .andExpect(unauthenticated());
        navigateur.perform(get("/connexion").param("error", ""))
                .andExpect(content().string(containsString("E-mail ou mot de passe incorrect.")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void uneRequeteSansJetonCsrfEstRefusee() throws Exception {
        navigateur.perform(post("/admin/entreprises")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void lAdministrateurSeDeconnecte() throws Exception {
        navigateur.perform(get("/admin")).andExpect(content().string(containsString("/deconnexion")));
        navigateur.perform(logout("/deconnexion"))
                .andExpect(redirectedUrl("/connexion?logout"))
                .andExpect(unauthenticated());
    }

    private static FormLoginRequestBuilder connexion(String email, String motDePasse) {
        return formLogin("/connexion").userParameter("email").passwordParam("motDePasse")
                .user(email).password(motDePasse);
    }
}
