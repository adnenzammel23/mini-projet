package tn.iit.stages.service.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Etudiant;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.exception.RessourceIntrouvable;

@Service
@Transactional
public class EtudiantServiceImpl implements EtudiantService {
    private final EtudiantRepository etudiants;
    public EtudiantServiceImpl(EtudiantRepository etudiants) { this.etudiants = etudiants; }
    @Override @Transactional(readOnly = true) public List<Etudiant> lister() { return etudiants.findAll(); }
    @Override @Transactional(readOnly = true) public Optional<Etudiant> trouver(Long id) { return etudiants.findById(id); }
    @Override public Etudiant creer(Etudiant e) { return etudiants.save(e); }
    @Override public Etudiant modifier(Long id, Etudiant source) {
        Etudiant cible = trouverOuEchouer(id);
        cible.setNom(source.getNom()); cible.setPrenom(source.getPrenom()); cible.setEmail(source.getEmail());
        cible.setMatricule(source.getMatricule()); cible.setFiliere(source.getFiliere()); cible.setNiveau(source.getNiveau());
        if (source.getMotDePasse() != null && !source.getMotDePasse().isBlank()) cible.setMotDePasse(source.getMotDePasse());
        return cible;
    }
    @Override public void supprimer(Long id) { etudiants.delete(trouverOuEchouer(id)); }
    private Etudiant trouverOuEchouer(Long id) { return etudiants.findById(id).orElseThrow(() -> new RessourceIntrouvable("Étudiant " + id + " introuvable")); }
}
