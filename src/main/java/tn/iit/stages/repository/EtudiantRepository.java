package tn.iit.stages.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    Optional<Etudiant> findByMatricule(String matricule);
    boolean existsByMatricule(String matricule);
}
