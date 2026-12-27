package tn.iit.stages.web.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.service.UtilisateurService;

/**
 * Tests des pages Thymeleaf. Base H2 séparée de celle d'ApiTest, et pas de {@code @Transactional}
 * sur les tests : une transaction ouverte cacherait les LazyInitializationException.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:mvc;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class MvcTest {
    @Autowired private MockMvc mvc;
    @Autowired private EtudiantService etudiants;
    @Autowired private EnseignantService enseignants;
    @Autowired private UtilisateurService utilisateurs;
    @Autowired private StageService stages;
    @Autowired private SuiviService suivi;

    private static RequestPostProcessor admin() { return user("admin@iit.tn").roles("ADMIN"); }
    private static RequestPostProcessor enseignant(int n) { return user("enseignant" + n + "@iit.tn").roles("ENSEIGNANT"); }
    private static RequestPostProcessor etudiant() { return user("etudiant1@iit.tn").roles("ETUDIANT"); }

    @Test
    void connexionPuisRedirectionSelonLeRole() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mvc.perform(post("/login").with(csrf()).param("username", "admin@iit.tn").param("password", "StageDemo2027!"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(get("/").with(admin())).andExpect(redirectedUrl("/admin/stages"));
        mvc.perform(get("/").with(enseignant(1))).andExpect(redirectedUrl("/enseignant/etudiants"));
        mvc.perform(get("/").with(etudiant())).andExpect(redirectedUrl("/app/"));
    }

    @Test
    void toutesLesPagesDAdministrationSAffichent() throws Exception {
        Long etudiant = idUtilisateur("etudiant1@iit.tn");
        Long enseignant = idUtilisateur("enseignant1@iit.tn");
        Long stage = stageDe(1);
        String[] pages = {"/admin/etudiants", "/admin/etudiants/nouveau", "/admin/etudiants/" + etudiant,
                "/admin/enseignants", "/admin/enseignants/nouveau", "/admin/enseignants/" + enseignant,
                "/admin/entreprises", "/admin/entreprises/nouveau",
                "/admin/stages", "/admin/stages?statut=PLANIFIE", "/admin/stages?statut=", "/admin/stages/nouveau",
                "/admin/stages/" + stage, "/admin/stages/" + stage + "/affectation"};
        for (String page : pages) {
            mvc.perform(get(page).with(admin())).andExpect(status().isOk())
                    .andExpect(content().string(containsString("Se déconnecter")));
        }
    }

    @Test
    void formulaireValideCreeUnEtudiantAvecMotDePasseEncode() throws Exception {
        mvc.perform(formulaireEtudiant("nouveau@iit.tn", "TEST001", "Secret123!"))
                .andExpect(redirectedUrl("/admin/etudiants"))
                .andExpect(flash().attribute("succes", "Étudiant ajouté."));
        var cree = etudiants.lister().stream().filter(e -> e.getEmail().equals("nouveau@iit.tn")).findFirst().orElseThrow();
        org.junit.jupiter.api.Assertions.assertTrue(cree.getMotDePasse().startsWith("$2"));

        // En modification, un mot de passe vide garde l'ancien.
        mvc.perform(avecChampsEtudiant(post("/admin/etudiants/" + cree.getId()), "nouveau@iit.tn", "TEST001", ""))
                .andExpect(redirectedUrl("/admin/etudiants"));
        org.junit.jupiter.api.Assertions.assertEquals(cree.getMotDePasse(),
                etudiants.trouver(cree.getId()).orElseThrow().getMotDePasse());

        mvc.perform(post("/admin/etudiants/" + cree.getId() + "/supprimer").with(admin()).with(csrf()))
                .andExpect(flash().attribute("succes", "Étudiant supprimé."));
    }

    @Test
    void formulaireInvalideAfficheLesErreursSousLesChamps() throws Exception {
        mvc.perform(post("/admin/etudiants/nouveau").with(admin()).with(csrf()).param("email", "pas-un-email"))
                .andExpect(status().isOk()).andExpect(view().name("admin/etudiant-form"))
                .andExpect(model().attributeHasFieldErrors("form", "nom", "prenom", "email", "matricule", "motDePasse"))
                .andExpect(content().string(containsString("Le nom est obligatoire")));
    }

    @Test
    void doublonEtSuppressionLieeAUnStageDonnentUnMessage() throws Exception {
        mvc.perform(formulaireEtudiant("etudiant1@iit.tn", "TEST002", "Secret123!"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("déjà utilisé")));
        mvc.perform(post("/admin/etudiants/" + idUtilisateur("etudiant1@iit.tn") + "/supprimer")
                        .with(admin()).with(csrf()))
                .andExpect(flash().attribute("erreur", "Impossible de supprimer un étudiant qui a un stage."));
        mvc.perform(post("/admin/enseignants/" + idUtilisateur("enseignant1@iit.tn") + "/supprimer")
                        .with(admin()).with(csrf()))
                .andExpect(flash().attributeExists("erreur"));
        mvc.perform(post("/admin/entreprises/nouveau").with(admin()).with(csrf()).param("raisonSociale", "TechNova"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("existe déjà")));
    }

    @Test
    void regleMetierDuStageAfficheeSurLeFormulaire() throws Exception {
        mvc.perform(post("/admin/stages/nouveau").with(admin()).with(csrf())
                        .param("sujet", "Dates inversées").param("dateDebut", "2027-05-01")
                        .param("dateFin", "2027-04-01").param("statut", "PLANIFIE")
                        .param("etudiantId", idUtilisateur("etudiant1@iit.tn").toString())
                        .param("entrepriseId", "1"))
                .andExpect(status().isOk()).andExpect(view().name("admin/stage-form"))
                .andExpect(content().string(containsString("postérieure")));
    }

    @Test
    void accesRefuseParRoleEtSansJetonCsrf() throws Exception {
        mvc.perform(get("/admin/stages")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/stages").with(etudiant())).andExpect(status().isForbidden());
        mvc.perform(get("/admin/stages").with(enseignant(1))).andExpect(status().isForbidden());
        mvc.perform(get("/enseignant/etudiants").with(etudiant())).andExpect(status().isForbidden());
        // L'administrateur passe SecurityConfig, mais n'est pas un encadrant.
        mvc.perform(get("/enseignant/etudiants").with(admin())).andExpect(status().isForbidden());
        mvc.perform(post("/admin/entreprises/nouveau").with(admin()).param("raisonSociale", "X"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/etudiants/999999").with(admin())).andExpect(status().isNotFound());
    }

    @Test
    void enseignantRefuseSurLeStageDUnAutre() throws Exception {
        Long stageDEnseignant2 = stageDe(2);
        Long etape = premiereEtape(stageDEnseignant2);
        String base = "/enseignant/stages/" + stageDEnseignant2;

        mvc.perform(get(base).with(enseignant(1))).andExpect(status().isForbidden());
        mvc.perform(post(base + "/etapes/" + etape + "/valider").with(enseignant(1)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post(base + "/observations").with(enseignant(1)).with(csrf())
                        .param("type", "OBSERVATION").param("contenu", "intrus"))
                .andExpect(status().isForbidden());
        mvc.perform(post(base + "/reunions").with(enseignant(1)).with(csrf())
                        .param("dateHeure", "2027-03-01T10:00").param("statut", "PLANIFIEE"))
                .andExpect(status().isForbidden());
        // Son propre stage, mais une étape qui appartient à un autre.
        mvc.perform(post("/enseignant/stages/" + stageDe(1) + "/etapes/" + etape + "/valider")
                        .with(enseignant(1)).with(csrf()))
                .andExpect(status().isForbidden());
        org.junit.jupiter.api.Assertions.assertTrue(suivi.observationsDuStage(stageDEnseignant2).isEmpty());
    }

    @Test
    void enseignantSuitSonStage() throws Exception {
        Long stage = stageDe(3);
        Long etape = premiereEtape(stage);
        String base = "/enseignant/stages/" + stage;
        suivi.declarerAvancement(etape, 100, "Terminé");

        mvc.perform(get("/enseignant/etudiants").with(enseignant(3))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Etudiant3")));
        mvc.perform(post(base + "/observations").with(enseignant(3)).with(csrf())
                        .param("type", "RECOMMANDATION").param("contenu", "<b>Ajouter des tests</b>"))
                .andExpect(redirectedUrl(base));
        mvc.perform(post(base + "/etapes/" + etape + "/valider").with(enseignant(3)).with(csrf()))
                .andExpect(flash().attribute("succes", "Étape validée."));
        mvc.perform(post(base + "/etapes/" + etape + "/valider").with(enseignant(3)).with(csrf()))
                .andExpect(flash().attributeExists("erreur"));
        mvc.perform(post(base + "/reunions").with(enseignant(3)).with(csrf())
                        .param("dateHeure", "2027-03-01T10:00").param("lieuOuLien", "Salle 12")
                        .param("statut", "PLANIFIEE"))
                .andExpect(redirectedUrl(base));
        Long reunion = suivi.reunionsDuStage(stage).get(0).getId();
        mvc.perform(get(base + "/reunions/" + reunion).with(enseignant(3))).andExpect(status().isOk())
                .andExpect(content().string(containsString("2027-03-01T10:00")));
        mvc.perform(post(base + "/reunions/" + reunion).with(enseignant(3)).with(csrf())
                        .param("dateHeure", "2027-03-01T10:00").param("statut", "TENUE")
                        .param("compteRendu", "Bon avancement"))
                .andExpect(redirectedUrl(base));
        mvc.perform(get(base).with(enseignant(3))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Bon avancement")))
                // th:text échappe le HTML saisi.
                .andExpect(content().string(containsString("&lt;b&gt;Ajouter des tests")));
        mvc.perform(post(base + "/observations").with(enseignant(3)).with(csrf()).param("type", "OBSERVATION"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Le texte est obligatoire")));
    }

    @Test
    void modificationsDesEnseignantsEntreprisesEtStages() throws Exception {
        mvc.perform(post("/admin/enseignants/nouveau").with(admin()).with(csrf()).param("nom", "Ajout")
                        .param("prenom", "Prof").param("email", "prof@iit.tn").param("motDePasse", "Secret123!")
                        .param("departement", "Informatique").param("specialite", "Réseaux"))
                .andExpect(redirectedUrl("/admin/enseignants"));
        Long prof = idUtilisateur("prof@iit.tn");
        // Email d'un autre compte : message sur le formulaire, pas d'erreur 500.
        mvc.perform(post("/admin/enseignants/" + prof).with(admin()).with(csrf()).param("nom", "Ajout")
                        .param("prenom", "Prof").param("email", "admin@iit.tn")
                        .param("departement", "Informatique").param("specialite", "Réseaux"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("déjà utilisé")));
        mvc.perform(post("/admin/enseignants/" + prof).with(admin()).with(csrf()).param("nom", "Modifie")
                        .param("prenom", "Prof").param("email", "prof@iit.tn")
                        .param("departement", "Informatique").param("specialite", "Sécurité"))
                .andExpect(redirectedUrl("/admin/enseignants"));
        org.junit.jupiter.api.Assertions.assertEquals("Sécurité",
                enseignants.trouver(prof).orElseThrow().getSpecialite());

        mvc.perform(get("/admin/entreprises/2").with(admin())).andExpect(status().isOk());
        mvc.perform(post("/admin/entreprises/2").with(admin()).with(csrf()).param("raisonSociale", "DataLab")
                        .param("secteur", "Données"))
                .andExpect(redirectedUrl("/admin/entreprises"));

        Long stage = stageDe(8);
        mvc.perform(post("/admin/stages/" + stage).with(admin()).with(csrf()).param("sujet", "Sujet modifié")
                        .param("dateDebut", "2027-02-01").param("dateFin", "2027-06-01").param("statut", "EN_COURS")
                        .param("etudiantId", idUtilisateur("etudiant8@iit.tn").toString())
                        .param("entrepriseId", "1"))
                .andExpect(redirectedUrl("/admin/stages"));
        mvc.perform(get("/admin/stages?statut=EN_COURS").with(admin()))
                .andExpect(content().string(containsString("Sujet modifié")));
    }

    @Test
    void dateImpossibleAfficheUnMessageEnFrancais() throws Exception {
        mvc.perform(post("/admin/stages/nouveau").with(admin()).with(csrf()).param("dateDebut", "20277-02-01"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Date invalide")));
    }

    @Test
    void enseignantRenvoieUneEtape() throws Exception {
        Long stage = stageDe(4);
        Long etape = premiereEtape(stage);
        suivi.declarerAvancement(etape, 100, "Fini");
        mvc.perform(post("/enseignant/stages/" + stage + "/etapes/" + etape + "/renvoyer")
                        .with(enseignant(1)).with(csrf()))
                .andExpect(flash().attribute("succes", "Étape renvoyée à l'étudiant."));
    }

    private MockHttpServletRequestBuilder formulaireEtudiant(String email, String matricule, String motDePasse) {
        return avecChampsEtudiant(post("/admin/etudiants/nouveau"), email, matricule, motDePasse);
    }

    private MockHttpServletRequestBuilder avecChampsEtudiant(MockHttpServletRequestBuilder requete, String email,
                                                             String matricule, String motDePasse) {
        return requete.with(admin()).with(csrf()).param("nom", "Test").param("prenom", "Nouveau")
                .param("email", email).param("matricule", matricule).param("filiere", "Informatique")
                .param("niveau", "3ème année").param("motDePasse", motDePasse);
    }

    private Long idUtilisateur(String email) {
        return utilisateurs.trouverParEmail(email).orElseThrow().getId();
    }

    /** Le stage de l'étudiant n ; les données de démonstration donnent enseignant1 à 3 aux étudiants 1 à 3. */
    private Long stageDe(int n) {
        return stages.stagesDeLEtudiant(idUtilisateur("etudiant" + n + "@iit.tn")).get(0).getId();
    }

    private Long premiereEtape(Long stageId) throws Exception {
        String page = mvc.perform(get("/api/mon-stage").with(user(emailDeLEtudiantDu(stageId)).roles("ETUDIANT")))
                .andReturn().getResponse().getContentAsString();
        return ((Number) com.jayway.jsonpath.JsonPath.read(page, "$.etapes[0].id")).longValue();
    }

    private String emailDeLEtudiantDu(Long stageId) {
        for (int n = 1; n <= 8; n++) {
            if (stageDe(n).equals(stageId)) return "etudiant" + n + "@iit.tn";
        }
        throw new IllegalStateException("Stage hors données de démonstration");
    }
}
