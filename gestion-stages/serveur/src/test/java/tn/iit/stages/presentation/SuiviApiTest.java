package tn.iit.stages.presentation;

import static org.springframework.http.MediaType.APPLICATION_JSON;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Stage;

@SpringBootTest(properties = "app.demo=false")
@AutoConfigureMockMvc
@Transactional
class SuiviApiTest {

    @Autowired
    private MockMvc client;
    @Autowired
    private EntityManager base;

    private Stage stage;
    private String cheminEncadrant;
    private String cheminEtudiant;

    @BeforeEach
    void preparer() {
        Enseignant enseignant = new Enseignant("Prof", "Un", "un@iit.example", "GL");
        Etudiant etudiant = new Etudiant("A-1", "Nom", "Prénom", "a1@iit.example", "GI");
        etudiant.affecterA(enseignant);
        Entreprise entreprise = new Entreprise("Accueil", "IT", "Sfax", "a@test.example");
        stage = new Stage(etudiant, entreprise, "Sujet", LocalDate.now(), LocalDate.now().plusMonths(4));
        base.persist(enseignant);
        base.persist(etudiant);
        base.persist(entreprise);
        base.persist(stage);
        base.flush();
        cheminEncadrant = "/api/enseignants/" + enseignant.getId() + "/stages/" + stage.getId();
        cheminEtudiant = "/api/etudiants/" + etudiant.getId() + "/stage";
    }

    @Test
    void laRechercheFiltreLesEtudiantsEtLesEnseignants() throws Exception {
        base.persist(new Etudiant("B-2", "Autre", "Personne", "b2@iit.example", "GI"));
        base.flush();

        client.perform(get("/api/etudiants").param("recherche", "prenom"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nomComplet").value("Prénom Nom"));
        client.perform(get("/api/etudiants")).andExpect(jsonPath("$.length()").value(2));
        client.perform(get("/api/enseignants").param("recherche", "prof"))
                .andExpect(jsonPath("$.length()").value(1));
        client.perform(get("/api/enseignants").param("recherche", "inconnu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void lEtudiantDeclareSonAvancement() throws Exception {
        client.perform(post(cheminEtudiant + "/avancements").contentType(APPLICATION_JSON)
                        .content("{\"pourcentage\": 40, \"travaux\": \"API terminée\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pourcentage").value(40));
    }

    @Test
    void unPourcentageHorsBornesEstRefuse() throws Exception {
        client.perform(post(cheminEtudiant + "/avancements").contentType(APPLICATION_JSON)
                        .content("{\"pourcentage\": 140, \"travaux\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.pourcentage").exists())
                .andExpect(jsonPath("$.erreurs.travaux").exists());
    }

    @Test
    void unLienDangereuxEstRefuse() throws Exception {
        client.perform(post(cheminEtudiant + "/livrables").contentType(APPLICATION_JSON)
                        .content("{\"titre\": \"Rapport\", \"lien\": \"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.lien").exists());
    }

    @Test
    void lEtudiantLitLesObservationsDeSonEncadrant() throws Exception {
        client.perform(post(cheminEncadrant + "/observations").contentType(APPLICATION_JSON)
                        .content("{\"type\": \"RECOMMANDATION\", \"contenu\": \"Ajouter des tests\"}"))
                .andExpect(status().isCreated());

        client.perform(get(cheminEtudiant))
                .andExpect(jsonPath("$.observations[0].contenu").value("Ajouter des tests"));
    }

    @Test
    void lEncadrantGereUneReunion() throws Exception {
        client.perform(post(cheminEncadrant + "/reunions").contentType(APPLICATION_JSON)
                        .content("{\"dateHeure\": \"2027-03-01T10:00\", \"objet\": \"Point\", \"lieu\": \"Bureau\"}"))
                .andExpect(status().isCreated());
        base.flush();
        String reunion = cheminEncadrant + "/reunions/" + stage.getReunions().get(0).getId();

        client.perform(put(reunion).contentType(APPLICATION_JSON)
                        .content("{\"dateHeure\": \"2027-03-02T10:00\", \"objet\": \"Revue\", \"lieu\": \"Visio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reunions[0].objet").value("Revue"));
        client.perform(delete(reunion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reunions").isEmpty());
    }

    @Test
    void uneEtapeHorsOrdreProvoqueUnConflit() throws Exception {
        client.perform(put(cheminEncadrant + "/etapes/SOUTENANCE/validation"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").exists());
        client.perform(put(cheminEncadrant + "/etapes/DEMARRAGE/validation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etapes[0].validee").value(true));
    }

    @Test
    void unAutreEnseignantNAccedePasAuStage() throws Exception {
        client.perform(get("/api/enseignants/999999/stages/" + stage.getId()))
                .andExpect(status().isNotFound());
    }
}
