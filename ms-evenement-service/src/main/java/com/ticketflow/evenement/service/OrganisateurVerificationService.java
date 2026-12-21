package com.ticketflow.evenement.service;

import com.ticketflow.evenement.client.UtilisateurClient;
import com.ticketflow.evenement.dto.UtilisateurDto;
import com.ticketflow.evenement.exception.AccesRefuseException;
import com.ticketflow.evenement.exception.RessourceIntrouvableException;
import com.ticketflow.evenement.exception.ServiceIndisponibleException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Verifie le role de l'organisateur aupres de ms-utilisateur-service (diagramme 8.2). */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganisateurVerificationService {

    private final UtilisateurClient utilisateurClient;

    @CircuitBreaker(name = "utilisateurService", fallbackMethod = "verificationImpossible")
    public void verifierOrganisateur(Long organisateurId) {
        UtilisateurDto utilisateur = utilisateurClient.getUtilisateur(organisateurId);
        if (!"ORGANISATEUR".equals(utilisateur.role()) && !"ADMINISTRATEUR".equals(utilisateur.role())) {
            throw new AccesRefuseException("Seul un organisateur peut creer un evenement");
        }
    }

    // L'utilisateur n'existe pas (404) : ce n'est pas une panne
    private void verificationImpossible(Long organisateurId, FeignException.NotFound e) {
        throw new RessourceIntrouvableException("Organisateur introuvable : id = " + organisateurId);
    }

    // Role refuse : on laisse passer l'exception telle quelle
    private void verificationImpossible(Long organisateurId, AccesRefuseException e) {
        throw e;
    }

    // ms-utilisateur ne repond pas ou circuit ouvert : 503, l'evenement n'est pas cree
    private void verificationImpossible(Long organisateurId, Exception e) {
        log.warn("ms-utilisateur-service indisponible : {}", e.getMessage());
        throw new ServiceIndisponibleException("Verification impossible, reessayez plus tard");
    }
}
