package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {
    @EntityGraph(attributePaths = "stage")
    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);
}
