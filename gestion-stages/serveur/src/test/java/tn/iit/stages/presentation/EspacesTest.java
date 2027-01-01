package tn.iit.stages.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;

@SpringBootTest(properties = {"app.demo=false", "app.admin.email=admin@test.example",
        "app.admin.password-hash=$2a$10$Uw.6YAfyhckA/EQBCl00zOhwdHQaH5UaJUtEN5pYyAsPr1rbrESTC"})
@AutoConfigureMockMvc
@Transactional
class EspacesTest {

    private static final String SECRET = "mot-de-passe";

    @Autowired
    private MockMvc client;
    @Autowired
    private EnseignantRepository enseignants;
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private PasswordEncoder encodeur;

    private Enseignant enseignant;
    private Etudiant etudiant;

    @BeforeEach
    void preparer() {
        String empreinte = encodeur.encode(SECRET);
        enseignant = new Enseignant("Prof", "Un", "un@iit.example", "GL");
        enseignant.definirMotDePasse(empreinte);
        enseignants.save(enseignant);
        etudiant = new Etudiant("A-1", "Nom", "Prénom", "a1@iit.example", "GI");
        etudiant.definirMotDePasse(empreinte);
        etudiant.affecterA(enseignant);
        etudiants.save(etudiant);
    }

    @Test
    void unVisiteurNOuvreAucunEspace() throws Exception {
        for (String chemin : new String[] {"/api/session", espace(enseignant), espace(enseignant) + "/etudiants",
                espace(etudiant) + "/stage", "/api/enseignants", "/api/etudiants"}) {
            client.perform(get(chemin))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Connectez-vous pour continuer."));
        }
    }

    @Test
    void lEnseignantOuvreSonEspace() throws Exception {
        MockHttpSession session = SessionApi.ouvrir(client, "UN@iit.example", SECRET);

        client.perform(get("/api/session").session(session))
                .andExpect(jsonPath("$.profil").value("ENSEIGNANT"))
                .andExpect(jsonPath("$.id").value(enseignant.getId()))
                .andExpect(jsonPath("$.nomComplet").value("Un Prof"));
        client.perform(get(espace(enseignant) + "/etudiants").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomComplet").value("Prénom Nom"));
    }

    @Test
    void lEtudiantOuvreSonEspace() throws Exception {
        MockHttpSession session = SessionApi.ouvrir(client, "a1@iit.example", SECRET);

        client.perform(get("/api/session").session(session))
                .andExpect(jsonPath("$.profil").value("ETUDIANT"))
                .andExpect(jsonPath("$.id").value(etudiant.getId()));
        client.perform(get(espace(etudiant) + "/stage").session(session)).andExpect(status().isNotFound());
    }

    @Test
    void chacunResteDansSonEspace() throws Exception {
        Enseignant autreEnseignant = enseignants.save(new Enseignant("Prof", "Deux", "deux@iit.example", "GL"));
        Etudiant autreEtudiant = etudiants.save(new Etudiant("B-2", "Autre", "Nom", "b2@iit.example", "GI"));
        MockHttpSession enseignantConnecte = SessionApi.ouvrir(client, "un@iit.example", SECRET);
        MockHttpSession etudiantConnecte = SessionApi.ouvrir(client, "a1@iit.example", SECRET);

        for (String chemin : new String[] {espace(autreEnseignant) + "/etudiants", espace(etudiant) + "/stage", "/api/etudiants"}) {
            client.perform(get(chemin).session(enseignantConnecte)).andExpect(status().isForbidden());
        }
        for (String chemin : new String[] {espace(autreEtudiant) + "/stage", espace(enseignant) + "/etudiants", "/api/enseignants"}) {
            client.perform(get(chemin).session(etudiantConnecte)).andExpect(status().isForbidden());
        }
        client.perform(post(espace(autreEtudiant) + "/stage/avancements").session(etudiantConnecte).with(csrf())
                        .contentType(APPLICATION_JSON).content("{\"pourcentage\": 40, \"travaux\": \"Intrus\"}"))
                .andExpect(status().isForbidden());
    }

    // Le même identifiant peut exister dans les deux tables : le rôle doit donc compter autant que lui.
    @Test
    void leMemeIdentifiantNeSuffitPas() throws Exception {
        MockHttpSession etudiantConnecte = SessionApi.ouvrir(client, "a1@iit.example", SECRET);

        client.perform(get("/api/enseignants/" + etudiant.getId()).session(etudiantConnecte))
                .andExpect(status().isForbidden());
    }

    @Test
    void uneMauvaiseConnexionEstRefusee() throws Exception {
        etudiants.save(new Etudiant("C-3", "Sans", "Accès", "c3@iit.example", "GI"));

        for (String[] identifiants : new String[][] {{"un@iit.example", "autre"}, {"inconnu@iit.example", SECRET},
                {"c3@iit.example", ""}, {"admin@test.example", "mot-de-passe-de-test"}}) {
            client.perform(SessionApi.connexion(identifiants[0], identifiants[1]))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou mot de passe incorrect."));
        }
    }

    @Test
    void lAdministrationResteSeparee() throws Exception {
        MockHttpSession enseignantConnecte = SessionApi.ouvrir(client, "un@iit.example", SECRET);

        client.perform(get("/admin").session(enseignantConnecte)).andExpect(redirectedUrl("/connexion"));
        client.perform(post("/connexion").with(csrf()).param("email", "un@iit.example").param("motDePasse", SECRET))
                .andExpect(redirectedUrl("/connexion?error"));
        client.perform(get("/api/session").with(user("admin@test.example").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void uneEcritureSansJetonCsrfEstRefusee() throws Exception {
        MockHttpSession session = SessionApi.ouvrir(client, "a1@iit.example", SECRET);

        client.perform(post(espace(etudiant) + "/stage/avancements").session(session)
                        .contentType(APPLICATION_JSON).content("{\"pourcentage\": 40, \"travaux\": \"Intrus\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void laDeconnexionFermeLEspace() throws Exception {
        MockHttpSession session = SessionApi.ouvrir(client, "un@iit.example", SECRET);

        client.perform(post("/api/deconnexion").session(session).with(csrf())).andExpect(status().isNoContent());
        client.perform(get(espace(enseignant)).session(session)).andExpect(status().isUnauthorized());
    }

    @Test
    void lAdministrateurDonneUnAcces() throws Exception {
        client.perform(enregistrer("/admin/etudiants", "c3@iit.example", "nouveau-secret"))
                .andExpect(redirectedUrl("/admin/etudiants"));
        SessionApi.ouvrir(client, "c3@iit.example", "nouveau-secret");

        // Un champ laissé vide garde le mot de passe actuel.
        Long id = etudiants.findByEmailIgnoreCase("c3@iit.example").orElseThrow().getId();
        client.perform(enregistrer("/admin/etudiants/" + id, "c4@iit.example", ""))
                .andExpect(redirectedUrl("/admin/etudiants"));
        SessionApi.ouvrir(client, "c4@iit.example", "nouveau-secret");
    }

    @Test
    void unAccesInvalideEstSignale() throws Exception {
        client.perform(enregistrer("/admin/etudiants", "c3@iit.example", "court"))
                .andExpect(content().string(containsString("Choisissez au moins 8 caractères.")));
        client.perform(enregistrer("/admin/etudiants", "c3@iit.example", "é".repeat(40)))
                .andExpect(content().string(containsString("Ce mot de passe est trop long.")));
        client.perform(enregistrer("/admin/etudiants", "un@iit.example", ""))
                .andExpect(content().string(containsString("Cet e-mail est déjà utilisé par un enseignant.")));
    }

    private static MockHttpServletRequestBuilder enregistrer(String chemin, String email, String motDePasse) {
        return post(chemin).with(user("admin").roles("ADMIN")).with(csrf()).param("matricule", "C-3").param("nom", "Nouveau")
                .param("prenom", "Compte").param("email", email).param("filiere", "GI").param("motDePasse", motDePasse);
    }

    private static String espace(Enseignant enseignant) {
        return "/api/enseignants/" + enseignant.getId();
    }

    private static String espace(Etudiant etudiant) {
        return "/api/etudiants/" + etudiant.getId();
    }
}
