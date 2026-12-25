package tn.iit.stages.service;

import java.util.List;
import java.util.Optional;
import tn.iit.stages.domain.Etudiant;

public interface EtudiantService {
    List<Etudiant> lister();
    Optional<Etudiant> trouver(Long id);
    Etudiant creer(Etudiant etudiant);
    Etudiant modifier(Long id, Etudiant etudiant);
    void supprimer(Long id);
}
