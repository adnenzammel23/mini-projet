package tn.iit.stages.web.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.TypeObservation;
import tn.iit.stages.service.SuiviService;

/**
 * Tests de l’API de bout en bout (sécurité, services, base H2) avec les données de démonstration.
 * Chaque test qui écrit utilise un étudiant différent : l’ordre d’exécution n’a pas d’importance.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ApiTest {
    private static final String MOT_DE_PASSE = "StageDemo2027!";
    private static final Cookie JETON = new Cookie("XSRF-TOKEN", "jeton-de-test");

    @Autowired private MockMvc mvc;
    @Autowired private SuiviService suivi;

    @Test
    void sansConnexionRepond401EnJson() throws Exception {
        mvc.perform(get("/api/mon-stage")).andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Vous devez vous connecter"));
    }

    @Test
    void mauvaisMotDePasseRepond401() throws Exception {
        connexion("etudiant1@iit.tn", "faux").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou mot de passe incorrect"));
    }

    @Test
    void moiRenvoieLeCompteSansMotDePasse() throws Exception {
        mvc.perform(get("/api/moi").session(session("etudiant1@iit.tn"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void chaqueRoleResteDansSonEspace() throws Exception {
        MockHttpSession etudiant = session("etudiant1@iit.tn");
        mvc.perform(get("/api/statistiques").session(etudiant)).andExpect(status().isForbidden());
        mvc.perform(get("/api/stages").session(etudiant)).andExpect(status().isForbidden());
        mvc.perform(get("/api/mon-stage").session(session("admin@iit.tn"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/mon-stage").session(session("enseignant1@iit.tn"))).andExpect(status().isForbidden());
    }

    @Test
    void monStageContientEntrepriseEncadrantEtCinqEtapes() throws Exception {
        mvc.perform(get("/api/mon-stage").session(session("etudiant1@iit.tn"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.entreprise.raisonSociale").value("TechNova"))
                .andExpect(jsonPath("$.encadrant.email").value("enseignant1@iit.tn"))
                .andExpect(jsonPath("$.etapes", hasSize(5)))
                .andExpect(jsonPath("$.etapes[0].titre").value("Cahier des charges"));
    }

    @Test
    void avancementPasseEnCoursPuisSoumisPuisValideNonModifiable() throws Exception {
        MockHttpSession session = session("etudiant2@iit.tn");
        int etape = premiereEtape(session);

        avancement(session, etape, 40).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_COURS"));
        avancement(session, etape, 100).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("SOUMISE"));
        suivi.validerEtape((long) etape);
        avancement(session, etape, 50).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Une étape validée ne peut plus être modifiée"));
    }

    @Test
    void avancementRefuseSurLEtapeDUnAutreEtudiant() throws Exception {
        int etapeDUnAutre = premiereEtape(session("etudiant3@iit.tn"));
        avancement(session("etudiant4@iit.tn"), etapeDUnAutre, 10).andExpect(status().isForbidden());
    }

    @Test
    void pourcentageHorsBornesRepond400ParChamp() throws Exception {
        MockHttpSession session = session("etudiant3@iit.tn");
        avancement(session, premiereEtape(session), 150).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.pourcentage").exists());
    }

    @Test
    void livrableDeposePuisListePuisRetire() throws Exception {
        MockHttpSession session = session("etudiant5@iit.tn");
        String corps = ecriture(post("/api/mon-stage/livrables"), session,
                "{\"titre\":\"Rapport v1\",\"url\":\"https://exemple.tn/rapport.pdf\"}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.dateDepot").exists())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(corps, "$.id");

        ecriture(delete("/api/livrables/" + id), session("etudiant6@iit.tn"), null).andExpect(status().isForbidden());
        mvc.perform(get("/api/mon-stage/livrables").session(session)).andExpect(jsonPath("$", hasSize(1)));
        ecriture(delete("/api/livrables/" + id), session, null).andExpect(status().isNoContent());
        mvc.perform(get("/api/mon-stage/livrables").session(session)).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void livrableAvecLienInvalideRepond400ParChamp() throws Exception {
        ecriture(post("/api/mon-stage/livrables"), session("etudiant5@iit.tn"),
                "{\"titre\":\"\",\"url\":\"javascript:alert(1)\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.titre").value("Le titre est obligatoire"))
                .andExpect(jsonPath("$.erreurs.url").exists());
    }

    @Test
    void observationDeLEncadrantVisibleParLEtudiant() throws Exception {
        MockHttpSession session = session("etudiant7@iit.tn");
        Integer stage = JsonPath.read(lire(session, "/api/mon-stage"), "$.id");
        suivi.ajouterObservation(stage.longValue(),
                new Observation(TypeObservation.RECOMMANDATION, "Ajouter des tests", null));
        mvc.perform(get("/api/mon-stage/observations").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("RECOMMANDATION"))
                .andExpect(jsonPath("$[0].contenu").value("Ajouter des tests"));
    }

    @Test
    void ecritureSansJetonCsrfRefusee() throws Exception {
        mvc.perform(post("/api/mon-stage/livrables").session(session("etudiant8@iit.tn"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"titre\":\"x\",\"url\":\"https://x.tn\"}")).andExpect(status().isForbidden());
    }

    @Test
    void adminConsulteStagesEtStatistiques() throws Exception {
        MockHttpSession admin = session("admin@iit.tn");
        mvc.perform(get("/api/statistiques").session(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(8))
                .andExpect(jsonPath("$.parEntreprise.TechNova").value(2));
        mvc.perform(get("/api/stages?statut=PLANIFIE").session(admin)).andExpect(jsonPath("$", hasSize(8)))
                .andExpect(jsonPath("$[0].etudiant").value(not("")));
        mvc.perform(get("/api/stages?statut=ANNULE").session(admin)).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/stages?statut=INCONNU").session(admin)).andExpect(status().isBadRequest());
    }

    private ResultActions connexion(String email, String motDePasse) throws Exception {
        return mvc.perform(post("/api/login").param("username", email).param("password", motDePasse)
                .cookie(JETON).header("X-XSRF-TOKEN", JETON.getValue()));
    }

    private MockHttpSession session(String email) throws Exception {
        return (MockHttpSession) connexion(email, MOT_DE_PASSE).andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }

    private String lire(MockHttpSession session, String url) throws Exception {
        return mvc.perform(get(url).session(session)).andReturn().getResponse().getContentAsString();
    }

    private int premiereEtape(MockHttpSession session) throws Exception {
        return JsonPath.read(lire(session, "/api/mon-stage"), "$.etapes[0].id");
    }

    private ResultActions avancement(MockHttpSession session, int etape, int pourcentage) throws Exception {
        return ecriture(patch("/api/etapes/" + etape + "/avancement"), session,
                "{\"pourcentage\":" + pourcentage + ",\"commentaire\":\"Point de la semaine\"}");
    }

    private ResultActions ecriture(MockHttpServletRequestBuilder requete, MockHttpSession session, String corps)
            throws Exception {
        requete.session(session).cookie(JETON).header("X-XSRF-TOKEN", JETON.getValue());
        if (corps != null) requete.contentType(MediaType.APPLICATION_JSON).content(corps);
        return mvc.perform(requete);
    }
}
