package tn.iit.stages.service;

import java.util.List;
import java.util.Optional;
import tn.iit.stages.domain.Enseignant;

public interface EnseignantService {
    List<Enseignant> lister();
    Optional<Enseignant> trouver(Long id);
    Enseignant creer(Enseignant enseignant);
    Enseignant modifier(Long id, Enseignant enseignant);
    void supprimer(Long id);
}
