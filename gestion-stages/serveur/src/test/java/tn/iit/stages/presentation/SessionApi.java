package tn.iit.stages.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// Connecte un enseignant ou un étudiant par le même chemin que le client CSR.
final class SessionApi {

    private SessionApi() {
    }

    static MockHttpServletRequestBuilder connexion(String email, String motDePasse) {
        return post("/api/connexion").with(csrf()).param("email", email).param("motDePasse", motDePasse);
    }

    static MockHttpSession ouvrir(MockMvc client, String email, String motDePasse) throws Exception {
        return (MockHttpSession) client.perform(connexion(email, motDePasse))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession();
    }
}
