package tn.iit.stages.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Administrateur;
import tn.iit.stages.domain.Entreprise;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.repository.AdministrateurRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;

@Component
public class DemoDataSeeder implements ApplicationRunner {
    private static final String DEMO_PASSWORD = "StageDemo2027!";
    private static final List<String> ETAPES_TYPES = List.of(
            "Cahier des charges", "Conception", "Réalisation", "Rapport", "Soutenance");

    private final UtilisateurRepository utilisateurs;
    private final AdministrateurRepository administrateurs;
    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UtilisateurRepository utilisateurs,
                          AdministrateurRepository administrateurs,
                          EnseignantRepository enseignants,
                          EtudiantRepository etudiants,
                          EntrepriseRepository entreprises,
                          StageRepository stages,
                          PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.administrateurs = administrateurs;
        this.enseignants = enseignants;
        this.etudiants = etudiants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (utilisateurs.count() != 0) return;

        administrateurs.save(new Administrateur(
                "Admin", "Pédagogique", "admin@iit.tn", passwordEncoder.encode(DEMO_PASSWORD)));

        List<Enseignant> encadrants = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            encadrants.add(enseignants.save(new Enseignant(
                    "Enseignant" + i, "Demo", "enseignant" + i + "@iit.tn",
                    passwordEncoder.encode(DEMO_PASSWORD), "Informatique", "Génie logiciel")));
        }

        List<Etudiant> stagiaires = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            stagiaires.add(etudiants.save(new Etudiant(
                    "Etudiant" + i, "Demo", "etudiant" + i + "@iit.tn",
                    passwordEncoder.encode(DEMO_PASSWORD), String.format("STG2027%03d", i),
                    "Informatique", "3ème année")));
        }

        List<Entreprise> societes = new ArrayList<>();
        String[] nomsEntreprises = {"TechNova", "DataLab", "SoftBridge", "DigitalWorks"};
        for (int i = 0; i < nomsEntreprises.length; i++) {
            societes.add(entreprises.save(new Entreprise(nomsEntreprises[i], "Technologies",
                    "Sfax, Tunisie", "contact" + (i + 1) + "@example.tn")));
        }

        LocalDate debut = LocalDate.of(2027, 2, 1);
        for (int i = 0; i < stagiaires.size(); i++) {
            Stage stage = new Stage("Stage de développement logiciel - étudiant " + (i + 1),
                    debut.plusDays(i), debut.plusMonths(4).plusDays(i), stagiaires.get(i),
                    societes.get(i % societes.size()));
            stage.setStatut(StatutStage.PLANIFIE);
            stage.setEncadrant(encadrants.get(i % encadrants.size()));
            for (int j = 0; j < ETAPES_TYPES.size(); j++) {
                stage.ajouterEtape(new Etape(ETAPES_TYPES.get(j), j + 1));
            }
            stages.save(stage);
        }
    }
}
