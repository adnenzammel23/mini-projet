package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
    @EntityGraph(attributePaths = "stage")
    List<Reunion> findByStageIdOrderByDateHeure(Long stageId);
}
