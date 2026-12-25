package tn.iit.stages.service.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Entreprise;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.exception.RegleMetierViolee;
import tn.iit.stages.service.exception.RessourceIntrouvable;

@Service
@Transactional
public class EntrepriseServiceImpl implements EntrepriseService {
    private final EntrepriseRepository entreprises;
    private final StageRepository stages;
    public EntrepriseServiceImpl(EntrepriseRepository entreprises, StageRepository stages) { this.entreprises = entreprises; this.stages = stages; }
    @Override @Transactional(readOnly = true) public List<Entreprise> lister() { return entreprises.findAll(); }
    @Override @Transactional(readOnly = true) public Optional<Entreprise> trouver(Long id) { return entreprises.findById(id); }
    @Override public Entreprise creer(Entreprise e) { return entreprises.save(e); }
    @Override public Entreprise modifier(Long id, Entreprise source) {
        Entreprise cible = trouverOuEchouer(id);
        cible.setRaisonSociale(source.getRaisonSociale()); cible.setSecteur(source.getSecteur());
        cible.setAdresse(source.getAdresse()); cible.setEmailContact(source.getEmailContact());
        return cible;
    }
    @Override public void supprimer(Long id) {
        Entreprise entreprise = trouverOuEchouer(id);
        if (stages.existsByEntrepriseId(id)) throw new RegleMetierViolee("Impossible de supprimer une entreprise liée à un stage");
        entreprises.delete(entreprise);
    }
    private Entreprise trouverOuEchouer(Long id) { return entreprises.findById(id).orElseThrow(() -> new RessourceIntrouvable("Entreprise " + id + " introuvable")); }
}
