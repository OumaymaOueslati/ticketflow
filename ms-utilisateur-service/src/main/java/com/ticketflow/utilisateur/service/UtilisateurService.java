package com.ticketflow.utilisateur.service;

import com.ticketflow.utilisateur.dto.UpdateUtilisateurRequest;
import com.ticketflow.utilisateur.dto.UtilisateurDto;
import com.ticketflow.utilisateur.entity.Utilisateur;
import com.ticketflow.utilisateur.exception.AccesRefuseException;
import com.ticketflow.utilisateur.exception.RegleMetierException;
import com.ticketflow.utilisateur.exception.RessourceIntrouvableException;
import com.ticketflow.utilisateur.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurDto getById(Long id) {
        return UtilisateurDto.from(trouver(id));
    }

    // Un utilisateur ne modifie que son propre compte (sauf l'administrateur)
    public UtilisateurDto update(Long id, UpdateUtilisateurRequest request, Long userIdConnecte, String roleConnecte) {
        if (!id.equals(userIdConnecte) && !"ADMINISTRATEUR".equals(roleConnecte)) {
            throw new AccesRefuseException("Vous ne pouvez modifier que votre propre compte");
        }
        Utilisateur utilisateur = trouver(id);
        if (request.nom() != null) {
            utilisateur.setNom(request.nom());
        }
        if (request.email() != null && !request.email().equals(utilisateur.getEmail())) {
            if (repository.existsByEmail(request.email())) {
                throw new RegleMetierException("Cet email est deja utilise");
            }
            utilisateur.setEmail(request.email());
        }
        if (request.motDePasse() != null) {
            utilisateur.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        }
        return UtilisateurDto.from(repository.save(utilisateur));
    }

    private Utilisateur trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur introuvable : id = " + id));
    }
}
