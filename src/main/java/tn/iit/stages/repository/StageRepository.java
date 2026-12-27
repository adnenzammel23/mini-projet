package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Stage;
import tn.iit.stages.domain.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {
    @Override
    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    Optional<Stage> findById(Long id);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findAllByOrderByDateDebutDesc();

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findByStatutOrderByDateDebutDesc(StatutStage statut);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findByEncadrantIdOrderByDateDebutDesc(Long enseignantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "encadrant"})
    List<Stage> findByEtudiantIdOrderByDateDebutDesc(Long etudiantId);

    boolean existsByEtudiantIdAndStatut(Long etudiantId, StatutStage statut);
    boolean existsByEtudiantId(Long etudiantId);
    boolean existsByEncadrantId(Long enseignantId);
    boolean existsByEntrepriseId(Long entrepriseId);
    long countByStatut(StatutStage statut);
}
