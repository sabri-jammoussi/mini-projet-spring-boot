package tn.iit.stages.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.domaine.modele.Enseignant;
import tn.iit.stages.domaine.modele.Entreprise;
import tn.iit.stages.domaine.modele.Etudiant;
import tn.iit.stages.domaine.modele.Stage;
import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EntrepriseRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;
import tn.iit.stages.domaine.repository.StageRepository;

@SpringBootTest(properties = "app.demo=false")
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class AdministrationSsrTest {

    @Autowired
    private MockMvc navigateur;
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private EnseignantRepository enseignants;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private StageRepository stages;

    private Etudiant etudiant;
    private Enseignant enseignant;
    private Entreprise entreprise;

    @BeforeEach
    void preparer() {
        etudiant = etudiants.save(new Etudiant("S-1", "Nom", "Prénom", "s1@iit.example", "GI"));
        enseignant = enseignants.save(new Enseignant("Prof", "Un", "un@iit.example", "GL"));
        entreprise = entreprises.save(new Entreprise("Accueil", "IT", "Sfax", "a@test.example"));
    }

    @Test
    void toutesLesPagesSAffichent() throws Exception {
        Long stageId = creerStage().getId();
        for (String page : new String[] {"/admin", "/admin/etudiants", "/admin/etudiants/nouveau",
                "/admin/etudiants/" + etudiant.getId(), "/admin/enseignants", "/admin/enseignants/nouveau",
                "/admin/enseignants/" + enseignant.getId(), "/admin/entreprises", "/admin/entreprises/nouveau",
                "/admin/entreprises/" + entreprise.getId(), "/admin/affectations", "/admin/stages",
                "/admin/stages/nouveau", "/admin/stages/" + stageId, "/admin/stages/" + stageId + "/modification"}) {
            navigateur.perform(get(page)).andExpect(status().isOk());
        }
    }

    @Test
    void uneSaisieInvalideRevientAuFormulaire() throws Exception {
        navigateur.perform(post("/admin/etudiants").with(csrf()).param("nom", "").param("email", "pas-un-email"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("saisie", "nom", "email", "matricule"));
    }

    @Test
    void unMatriculeDejaPrisEstSignaleDansLeFormulaire() throws Exception {
        navigateur.perform(post("/admin/etudiants").with(csrf()).param("matricule", "S-1").param("nom", "A").param("prenom", "B")
                        .param("email", "autre@iit.example").param("filiere", "GI"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ce matricule est déjà attribué.")));
    }

    @Test
    void uneDateIllisibleRevientAuFormulaire() throws Exception {
        navigateur.perform(post("/admin/stages").with(csrf()).param("etudiantId", etudiant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString()).param("sujet", "Sujet")
                        .param("dateDebut", "demain").param("dateFin", "2027-06-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Valeur invalide")));
    }

    @Test
    void unStageSEnregistreDepuisLeFormulaire() throws Exception {
        navigateur.perform(post("/admin/stages").with(csrf()).param("etudiantId", etudiant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString()).param("sujet", "Sujet")
                        .param("dateDebut", "2027-02-01").param("dateFin", "2027-06-01"))
                .andExpect(redirectedUrl("/admin/stages"));

        assertThat(stages.existsByEtudiantId(etudiant.getId())).isTrue();
    }

    @Test
    void lAdministrateurAffecteUnEncadrant() throws Exception {
        navigateur.perform(post("/admin/affectations").with(csrf()).param("etudiantId", etudiant.getId().toString())
                        .param("enseignantId", enseignant.getId().toString()))
                .andExpect(redirectedUrl("/admin/affectations"));

        assertThat(etudiant.getEncadrant()).isEqualTo(enseignant);
    }

    @Test
    void uneEntrepriseUtiliseeNeSeSupprimePas() throws Exception {
        creerStage();

        navigateur.perform(post("/admin/entreprises/{id}/suppression", entreprise.getId()).with(csrf()))
                .andExpect(flash().attributeExists("echec"));

        assertThat(entreprises.findById(entreprise.getId())).isPresent();
    }

    @Test
    void unStageInconnuAfficheUnePage404() throws Exception {
        navigateur.perform(get("/admin/stages/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Stage introuvable.")));
    }

    private Stage creerStage() {
        return stages.save(new Stage(etudiant, entreprise, "Sujet", LocalDate.now(), LocalDate.now().plusMonths(4)));
    }
}
