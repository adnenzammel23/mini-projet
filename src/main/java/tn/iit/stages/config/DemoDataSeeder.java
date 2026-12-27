package tn.iit.stages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Administrateur;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.domain.Entreprise;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.domain.Livrable;
import tn.iit.stages.domain.Observation;
import tn.iit.stages.domain.Reunion;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutEtape;
import tn.iit.stages.domain.StatutReunion;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.domain.TypeObservation;
import tn.iit.stages.repository.AdministrateurRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;

/** Ajoute un jeu de démonstration lié et complète les tables jusqu'aux seuils fixés. */
@Component
public class DemoDataSeeder implements ApplicationRunner {
    private static final String DEMO_PASSWORD = "StageDemo2027!";
    private static final int ADMINISTRATEURS_CIBLE = 20;
    private static final int ENSEIGNANTS_CIBLE = 20;
    private static final int ETUDIANTS_CIBLE = 30;
    private static final int ENTREPRISES_CIBLE = 20;
    private static final int REUNIONS_PAR_STAGE = 2;
    private static final int OBSERVATIONS_PAR_STAGE = 2;
    private static final int LIVRABLES_PAR_STAGE = 2;
    private static final List<String> ETAPES_TYPES = List.of(
            "Cahier des charges", "Conception", "Réalisation", "Rapport", "Soutenance");
    private static final List<String> ENTREPRISES = List.of(
            "TechNova", "DataLab", "SoftBridge", "DigitalWorks", "SfaxTech", "CodeWave",
            "InnovateTN", "CloudMakers", "PixelForge", "DevNest", "Smart Systems",
            "Northstar IT", "Tunisia Digital", "Blue Horizon", "MedTech Solutions",
            "Open Source Lab", "Carthage Software", "Olive Tree Analytics", "Sahara Networks",
            "Future Factory");
    private static final List<String> SUJETS = List.of(
            "Application de gestion des stages", "Plateforme de suivi des candidats",
            "Tableau de bord de ventes", "API de gestion de bibliothèques",
            "Application mobile de réservation", "Portail de gestion des congés",
            "Outil de visualisation des données", "Plateforme de formation en ligne",
            "Automatisation des tests logiciels", "Service de suivi des incidents");
    private static final List<String> OBSERVATIONS = List.of(
            "Bonne progression. Pensez à documenter les choix techniques.",
            "Clarifiez les critères de validation avant de commencer l’implémentation.",
            "La conception est cohérente avec le besoin exprimé.",
            "Ajoutez des exemples de tests dans le rapport.",
            "Continuez à découper le travail en tâches courtes et vérifiables.");

    private final UtilisateurRepository utilisateurs;
    private final AdministrateurRepository administrateurs;
    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final EtapeRepository etapes;
    private final ReunionRepository reunions;
    private final ObservationRepository observations;
    private final LivrableRepository livrables;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UtilisateurRepository utilisateurs,
                          AdministrateurRepository administrateurs,
                          EnseignantRepository enseignants,
                          EtudiantRepository etudiants,
                          EntrepriseRepository entreprises,
                          StageRepository stages,
                          EtapeRepository etapes,
                          ReunionRepository reunions,
                          ObservationRepository observations,
                          LivrableRepository livrables,
                          PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.administrateurs = administrateurs;
        this.enseignants = enseignants;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.etapes = etapes;
        this.reunions = reunions;
        this.observations = observations;
        this.livrables = livrables;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        creerAdministrateurs();
        creerEnseignants();
        creerEtudiants();
        creerEntreprises();
        creerStagesManquants();
        completerSuiviDesStages();
    }

    private void creerAdministrateurs() {
        for (int numero = 1; administrateurs.count() < ADMINISTRATEURS_CIBLE; numero++) {
            String email = numero == 1 ? "admin@iit.tn" : "admin" + numero + "@iit.tn";
            if (!utilisateurs.existsByEmail(email)) {
                administrateurs.save(new Administrateur("Administrateur" + numero, "Pédagogique",
                        email, passwordEncoder.encode(DEMO_PASSWORD)));
            }
        }
    }

    private void creerEnseignants() {
        for (int numero = 1; enseignants.count() < ENSEIGNANTS_CIBLE; numero++) {
            String email = "enseignant" + numero + "@iit.tn";
            if (!utilisateurs.existsByEmail(email)) {
                enseignants.save(new Enseignant("Enseignant" + numero, "Encadrant", email,
                        passwordEncoder.encode(DEMO_PASSWORD),
                        numero % 2 == 0 ? "Génie logiciel" : "Informatique",
                        numero % 3 == 0 ? "Bases de données" : "Développement logiciel"));
            }
        }
    }

    private void creerEtudiants() {
        for (int numero = 1; etudiants.count() < ETUDIANTS_CIBLE; numero++) {
            String email = "etudiant" + numero + "@iit.tn";
            String matricule = String.format("STG2027%03d", numero);
            if (!utilisateurs.existsByEmail(email) && !etudiants.existsByMatricule(matricule)) {
                etudiants.save(new Etudiant("Etudiant" + numero, "Demo", email,
                        passwordEncoder.encode(DEMO_PASSWORD), matricule,
                        numero % 2 == 0 ? "Génie logiciel" : "Informatique",
                        numero % 3 == 0 ? "4ème année" : "3ème année"));
            }
        }
    }

    private void creerEntreprises() {
        for (String raisonSociale : ENTREPRISES) {
            if (entreprises.count() >= ENTREPRISES_CIBLE) break;
            boolean existe = entreprises.findAll().stream()
                    .anyMatch(e -> e.getRaisonSociale().equals(raisonSociale));
            if (!existe) {
                int numero = ENTREPRISES.indexOf(raisonSociale) + 1;
                entreprises.save(new Entreprise(raisonSociale,
                        numero % 2 == 0 ? "Conseil informatique" : "Technologies",
                        "Sfax, Tunisie", "contact" + numero + "@example.tn"));
            }
        }
    }

    private void creerStagesManquants() {
        List<Etudiant> tousLesEtudiants = etudiants.findAll(Sort.by(Sort.Direction.ASC, "id"));
        List<Enseignant> tousLesEnseignants = enseignants.findAll(Sort.by(Sort.Direction.ASC, "id"));
        List<Entreprise> toutesLesEntreprises = entreprises.findAll(Sort.by(Sort.Direction.ASC, "id"));
        LocalDate aujourdHui = LocalDate.now();

        for (int i = 0; i < tousLesEtudiants.size(); i++) {
            Etudiant etudiant = tousLesEtudiants.get(i);
            if (stages.existsByEtudiantId(etudiant.getId())) continue;

            int numero = i + 1;
            LocalDate debut = aujourdHui.minusDays((numero % 3) * 20L);
            Stage stage = new Stage(SUJETS.get((numero - 1) % SUJETS.size()) + " — cohorte " + numero,
                    debut, debut.plusMonths(4), etudiant,
                    toutesLesEntreprises.get((numero - 1) % toutesLesEntreprises.size()));
            stage.setEncadrant(tousLesEnseignants.get((numero - 1) % tousLesEnseignants.size()));
            stage.setStatut(statutStage(numero));
            ajouterEtapesTypes(stage, numero);
            stages.save(stage);
        }
    }

    private void completerSuiviDesStages() {
        List<Stage> tousLesStages = stages.findAll(Sort.by(Sort.Direction.ASC, "id"));
        LocalDateTime maintenant = LocalDateTime.now();

        for (int index = 0; index < tousLesStages.size(); index++) {
            Stage stage = tousLesStages.get(index);
            int numero = index + 1;
            ajouterEtapesManquantes(stage, numero);
            ajouterReunionsManquantes(stage, numero, maintenant);
            ajouterObservationsManquantes(stage, numero, maintenant);
            ajouterLivrablesManquants(stage, numero, maintenant);
        }
    }

    private void ajouterEtapesTypes(Stage stage, int numeroStage) {
        for (int i = 0; i < ETAPES_TYPES.size(); i++) {
            Etape etape = new Etape(ETAPES_TYPES.get(i), i + 1);
            int pourcentage = ((numeroStage + i * 2) % 5) * 20;
            etape.setPourcentage(pourcentage);
            if (pourcentage == 0) {
                etape.setStatut(StatutEtape.A_FAIRE);
            } else if (pourcentage == 100) {
                etape.setStatut(numeroStage % 2 == 0 ? StatutEtape.VALIDEE : StatutEtape.SOUMISE);
                if (etape.getStatut() == StatutEtape.VALIDEE) {
                    etape.setDateValidation(LocalDateTime.now().minusDays(2));
                }
            } else {
                etape.setStatut(StatutEtape.EN_COURS);
            }
            stage.ajouterEtape(etape);
        }
    }

    private void ajouterEtapesManquantes(Stage stage, int numeroStage) {
        int nombreExistant = etapes.findByStageIdOrderByOrdre(stage.getId()).size();
        for (int ordre = nombreExistant + 1; ordre <= ETAPES_TYPES.size(); ordre++) {
            Etape etape = new Etape(ETAPES_TYPES.get(ordre - 1), ordre);
            etape.setCommentaire("Étape de démonstration pour le stage " + numeroStage);
            stage.ajouterEtape(etape);
        }
    }

    private void ajouterReunionsManquantes(Stage stage, int numeroStage, LocalDateTime maintenant) {
        int existantes = reunions.findByStageIdOrderByDateHeure(stage.getId()).size();
        for (int numero = existantes + 1; numero <= REUNIONS_PAR_STAGE; numero++) {
            Reunion reunion = new Reunion(maintenant.minusDays(numeroStage + numero * 7L),
                    numero % 2 == 0 ? "Salle de suivi — IIT" : "https://meet.example.tn/stage-" + numeroStage);
            reunion.setStatut(StatutReunion.TENUE);
            reunion.setCompteRendu("Point " + numero + " : avancement, blocages et prochaines actions.");
            stage.ajouterReunion(reunion);
        }
    }

    private void ajouterObservationsManquantes(Stage stage, int numeroStage, LocalDateTime maintenant) {
        int existantes = observations.findByStageIdOrderByDateDesc(stage.getId()).size();
        for (int numero = existantes + 1; numero <= OBSERVATIONS_PAR_STAGE; numero++) {
            TypeObservation type = numero % 2 == 0 ? TypeObservation.RECOMMANDATION : TypeObservation.OBSERVATION;
            String contenu = OBSERVATIONS.get((numeroStage + numero - 2) % OBSERVATIONS.size());
            stage.ajouterObservation(new Observation(type, contenu,
                    maintenant.minusDays(numeroStage + numero * 3L)));
        }
    }

    private void ajouterLivrablesManquants(Stage stage, int numeroStage, LocalDateTime maintenant) {
        int existants = livrables.findByStageIdOrderByDateDepotDesc(stage.getId()).size();
        for (int numero = existants + 1; numero <= LIVRABLES_PAR_STAGE; numero++) {
            String slug = "stage-" + numeroStage + "/livrable-" + numero;
            stage.ajouterLivrable(new Livrable("Livrable " + numero + " — stage " + numeroStage,
                    "https://example.edu/" + slug, maintenant.minusDays(numeroStage + numero * 2L)));
        }
    }

    private StatutStage statutStage(int numero) {
        return switch (numero % 4) {
            case 0 -> StatutStage.TERMINE;
            case 1 -> StatutStage.EN_COURS;
            case 2 -> StatutStage.PLANIFIE;
            default -> StatutStage.ANNULE;
        };
    }
}
