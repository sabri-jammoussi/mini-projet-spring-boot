package tn.iit.stages.presentation;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.modele.TypeEtape;

@SpringBootTest(properties = "app.demo=false")
@AutoConfigureMockMvc
@Transactional
class SuiviApiTest {

    @Autowired
    private MockMvc client;
    @Autowired
    private EntityManager base;
    @Autowired
    private PasswordEncoder encodeur;

    private MockHttpSession encadrant;
    private MockHttpSession stagiaire;
    private Stage stage;
    private String cheminEncadrant;
    private String cheminEtudiant;

    @BeforeEach
    void preparer() throws Exception {
        Enseignant enseignant = new Enseignant("Prof", "Un", "un@iit.example", "GL");
        Etudiant etudiant = new Etudiant("A-1", "Nom", "Prénom", "a1@iit.example", "GI");
        etudiant.affecterA(enseignant);
        String empreinte = encodeur.encode("mot-de-passe");
        enseignant.definirMotDePasse(empreinte);
        etudiant.definirMotDePasse(empreinte);
        Entreprise entreprise = new Entreprise("Accueil", "IT", "Sfax", "a@test.example");
        stage = new Stage(etudiant, entreprise, "Sujet", LocalDate.now(), LocalDate.now().plusMonths(4));
        base.persist(enseignant);
        base.persist(etudiant);
        base.persist(entreprise);
        base.persist(stage);
        base.flush();
        cheminEncadrant = "/api/enseignants/" + enseignant.getId() + "/stages/" + stage.getId();
        cheminEtudiant = "/api/etudiants/" + etudiant.getId() + "/stage";
        encadrant = SessionApi.ouvrir(client, "un@iit.example", "mot-de-passe");
        stagiaire = SessionApi.ouvrir(client, "a1@iit.example", "mot-de-passe");
    }

    @Test
    void lEtudiantDeclareSonAvancement() throws Exception {
        client.perform(post(cheminEtudiant + "/avancements").session(stagiaire).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"pourcentage\": 40, \"travaux\": \"API terminée\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pourcentage").value(40));
    }

    @Test
    void unPourcentageHorsBornesEstRefuse() throws Exception {
        client.perform(post(cheminEtudiant + "/avancements").session(stagiaire).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"pourcentage\": 140, \"travaux\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.pourcentage").exists())
                .andExpect(jsonPath("$.erreurs.travaux").exists());
    }

    @Test
    void unLienDangereuxEstRefuse() throws Exception {
        client.perform(post(cheminEtudiant + "/livrables").session(stagiaire).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"titre\": \"Rapport\", \"lien\": \"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.lien").exists());
    }

    @Test
    void lEtudiantLitLesObservationsDeSonEncadrant() throws Exception {
        client.perform(post(cheminEncadrant + "/observations").session(encadrant).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"type\": \"RECOMMANDATION\", \"contenu\": \"Ajouter des tests\"}"))
                .andExpect(status().isCreated());

        client.perform(get(cheminEtudiant).session(stagiaire))
                .andExpect(jsonPath("$.observations[0].contenu").value("Ajouter des tests"));
    }

    @Test
    void lEncadrantGereUneReunion() throws Exception {
        client.perform(post(cheminEncadrant + "/reunions").session(encadrant).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"dateHeure\": \"2027-03-01T10:00\", \"objet\": \"Point\", \"lieu\": \"Bureau\"}"))
                .andExpect(status().isCreated());
        base.flush();
        String reunion = cheminEncadrant + "/reunions/" + stage.getReunions().get(0).getId();

        client.perform(put(reunion).session(encadrant).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"dateHeure\": \"2027-03-02T10:00\", \"objet\": \"Revue\", \"lieu\": \"Visio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reunions[0].objet").value("Revue"));
        client.perform(delete(reunion).session(encadrant).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reunions").isEmpty());
    }

    @Test
    void unStageTermineRefuseUneNouvelleReunion() throws Exception {
        for (TypeEtape etape : TypeEtape.values()) {
            client.perform(put(cheminEncadrant + "/etapes/" + etape + "/validation").session(encadrant).with(csrf()))
                    .andExpect(status().isOk());
        }

        client.perform(post(cheminEncadrant + "/reunions").session(encadrant).with(csrf()).contentType(APPLICATION_JSON)
                        .content("{\"dateHeure\": \"2027-09-01T10:00\", \"objet\": \"Bilan\", \"lieu\": \"Bureau\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ce stage est terminé, aucune nouvelle réunion ne peut être planifiée."));
    }

    @Test
    void uneEtapeHorsOrdreProvoqueUnConflit() throws Exception {
        client.perform(put(cheminEncadrant + "/etapes/SOUTENANCE/validation").session(encadrant).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").exists());
        client.perform(put(cheminEncadrant + "/etapes/DEMARRAGE/validation").session(encadrant).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etapes[0].validee").value(true));
    }

    @Test
    void unEnseignantNAccedePasAuStageDUnAutre() throws Exception {
        Enseignant autre = new Enseignant("Prof", "Deux", "deux@iit.example", "GL");
        autre.definirMotDePasse(encodeur.encode("mot-de-passe"));
        base.persist(autre);
        base.flush();

        client.perform(get("/api/enseignants/" + autre.getId() + "/stages/" + stage.getId())
                        .session(SessionApi.ouvrir(client, "deux@iit.example", "mot-de-passe")))
                .andExpect(status().isNotFound());
    }
}
