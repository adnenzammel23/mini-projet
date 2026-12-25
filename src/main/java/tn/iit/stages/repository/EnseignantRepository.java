package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.domain.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> { }
