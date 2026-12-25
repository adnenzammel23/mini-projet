package tn.iit.stages.service.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Enseignant;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;

@Service
@Transactional
public class EnseignantServiceImpl implements EnseignantService {
    private final EnseignantRepository enseignants;
    private final StageRepository stages;
    public EnseignantServiceImpl(EnseignantRepository enseignants, StageRepository stages) { this.enseignants = enseignants; this.stages = stages; }
    @Override @Transactional(readOnly = true) public List<Enseignant> lister() { return enseignants.findAll(); }
    @Override @Transactional(readOnly = true) public Optional<Enseignant> trouver(Long id) { return enseignants.findById(id); }
    @Override public Enseignant creer(Enseignant e) { return enseignants.save(e); }
    @Override public Enseignant modifier(Long id, Enseignant source) {
        Enseignant cible = trouverOuEchouer(id);
        cible.setNom(source.getNom()); cible.setPrenom(source.getPrenom()); cible.setEmail(source.getEmail());
        cible.setDepartement(source.getDepartement()); cible.setSpecialite(source.getSpecialite());
        if (source.getMotDePasse() != null && !source.getMotDePasse().isBlank()) cible.setMotDePasse(source.getMotDePasse());
        return cible;
    }
    @Override public void supprimer(Long id) {
        Enseignant enseignant = trouverOuEchouer(id);
        if (stages.existsByEncadrantId(id)) throw new RegleMetierViolee("Impossible de supprimer un enseignant affecté à un stage");
        enseignants.delete(enseignant);
    }
    private Enseignant trouverOuEchouer(Long id) { return enseignants.findById(id).orElseThrow(() -> new RessourceIntrouvable("Enseignant " + id + " introuvable")); }
}
