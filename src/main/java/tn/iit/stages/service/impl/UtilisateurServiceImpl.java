package tn.iit.stages.service.impl;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.domain.Utilisateur;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.UtilisateurService;

@Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurs) { this.utilisateurs = utilisateurs; }

    @Override public Optional<Utilisateur> trouverParEmail(String email) { return utilisateurs.findByEmail(email); }
}
