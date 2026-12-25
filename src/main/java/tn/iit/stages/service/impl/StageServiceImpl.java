package tn.iit.stages.service.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.domain.Etape;
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;

@Service
@Transactional
public class StageServiceImpl implements StageService {
    private static final List<String> ETAPES_TYPES = List.of("Cahier des charges", "Conception", "Réalisation", "Rapport", "Soutenance");
    private final StageRepository stages;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final EntrepriseRepository entreprises;

    public StageServiceImpl(StageRepository stages, EtudiantRepository etudiants, EnseignantRepository enseignants,
                            EntrepriseRepository entreprises) {
        this.stages = stages; this.etudiants = etudiants; this.enseignants = enseignants; this.entreprises = entreprises;
    }

    @Override @Transactional(readOnly = true)
    public List<Stage> lister(StatutStage statut) {
        return statut == null ? stages.findAllByOrderByDateDebutDesc() : stages.findByStatutOrderByDateDebutDesc(statut);
    }

    @Override @Transactional(readOnly = true) public Optional<Stage> trouver(Long id) { return stages.findById(id); }

    @Override public Stage creer(Stage stage) {
        verifierDates(stage);
        if (stage.getStatut() == StatutStage.EN_COURS && stages.existsByEtudiantIdAndStatut(stage.getEtudiant().getId(), StatutStage.EN_COURS)) {
            throw new RegleMetierViolee("Un étudiant ne peut pas avoir deux stages en cours");
        }
        if (stage.getEtapes().isEmpty()) {
            for (int i = 0; i < ETAPES_TYPES.size(); i++) stage.ajouterEtape(new Etape(ETAPES_TYPES.get(i), i + 1));
        }
        return stages.save(stage);
    }

    @Override public Stage modifier(Long id, Stage source) {
        Stage cible = trouverOuEchouer(id);
        verifierDates(source);
        if (source.getStatut() == StatutStage.EN_COURS
                && stages.existsByEtudiantIdAndStatut(source.getEtudiant().getId(), StatutStage.EN_COURS)
                && !(cible.getStatut() == StatutStage.EN_COURS && cible.getEtudiant().getId().equals(source.getEtudiant().getId()))) {
            throw new RegleMetierViolee("Un étudiant ne peut pas avoir deux stages en cours");
        }
        cible.setSujet(source.getSujet()); cible.setDateDebut(source.getDateDebut()); cible.setDateFin(source.getDateFin());
        cible.setStatut(source.getStatut()); cible.setEntreprise(source.getEntreprise()); cible.setEtudiant(source.getEtudiant());
        return cible;
    }

    @Override public Stage affecterEncadrant(Long stageId, Long enseignantId) {
        Stage stage = trouverOuEchouer(stageId);
        Enseignant enseignant = enseignants.findById(enseignantId)
                .orElseThrow(() -> new RessourceIntrouvable("Enseignant " + enseignantId + " introuvable"));
        stage.setEncadrant(enseignant);
        return stage;
    }

    @Override @Transactional(readOnly = true)
    public List<Stage> stagesDeLEncadrant(Long enseignantId) {
        if (!enseignants.existsById(enseignantId)) throw new RessourceIntrouvable("Enseignant " + enseignantId + " introuvable");
        return stages.findByEncadrantIdOrderByDateDebutDesc(enseignantId);
    }

    @Override @Transactional(readOnly = true)
    public List<Stage> stagesDeLEtudiant(Long etudiantId) {
        if (!etudiants.existsById(etudiantId)) throw new RessourceIntrouvable("Étudiant " + etudiantId + " introuvable");
        return stages.findByEtudiantIdOrderByDateDebutDesc(etudiantId);
    }

    @Override @Transactional(readOnly = true)
    public Optional<Stage> stageDeLEtudiant(Etudiant etudiant) {
        if (etudiant == null || etudiant.getId() == null) return Optional.empty();
        List<Stage> stagesEtudiant = stages.findByEtudiantIdOrderByDateDebutDesc(etudiant.getId());
        return stagesEtudiant.stream().filter(s -> s.getStatut() == StatutStage.EN_COURS).findFirst()
                .or(() -> stagesEtudiant.stream().filter(s -> s.getStatut() == StatutStage.PLANIFIE).findFirst());
    }

    private Stage trouverOuEchouer(Long id) {
        return stages.findById(id).orElseThrow(() -> new RessourceIntrouvable("Stage " + id + " introuvable"));
    }

    private void verifierDates(Stage stage) {
        if (stage.getDateDebut() == null || stage.getDateFin() == null || !stage.getDateFin().isAfter(stage.getDateDebut())) {
            throw new RegleMetierViolee("La date de fin du stage doit être postérieure à sa date de début");
        }
        if (stage.getEtudiant() == null || stage.getEtudiant().getId() == null || !etudiants.existsById(stage.getEtudiant().getId())) {
            throw new RessourceIntrouvable("Étudiant du stage introuvable");
        }
        if (stage.getEntreprise() == null || stage.getEntreprise().getId() == null || !entreprises.existsById(stage.getEntreprise().getId())) {
            throw new RessourceIntrouvable("Entreprise du stage introuvable");
        }
    }
}
