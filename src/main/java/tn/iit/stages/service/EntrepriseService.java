package tn.iit.stages.service;

import java.util.List;
import java.util.Optional;
import tn.iit.stages.domain.Entreprise;

public interface EntrepriseService {
    List<Entreprise> lister();
    Optional<Entreprise> trouver(Long id);
    Entreprise creer(Entreprise entreprise);
    Entreprise modifier(Long id, Entreprise entreprise);
    void supprimer(Long id);
}
