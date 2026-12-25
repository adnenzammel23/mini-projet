package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Etape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {
    @EntityGraph(attributePaths = {"stage", "stage.etudiant", "stage.encadrant"})
    List<Etape> findByStageIdOrderByOrdre(Long stageId);
}
