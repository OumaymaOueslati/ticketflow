package com.ticketflow.billetterie.service;

import com.ticketflow.billetterie.client.EvenementClient;
import com.ticketflow.billetterie.client.FeignErreurs;
import com.ticketflow.billetterie.dto.EvenementDto;
import com.ticketflow.billetterie.dto.PlacesRequest;
import com.ticketflow.billetterie.exception.ServiceIndisponibleException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Appels vers ms-evenement-service proteges par le Circuit Breaker "evenementService".
 * Timeout de 2 s (config-repo) : sans reponse, on renvoie un 503 clair (diagramme 8.1).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvenementServiceClient {

    private static final String MESSAGE_503 = "Service indisponible, reessayez plus tard";

    private final EvenementClient evenementClient;

    @CircuitBreaker(name = "evenementService", fallbackMethod = "repliEvenement")
    public EvenementDto getEvenement(Long evenementId) {
        return evenementClient.getEvenement(evenementId);
    }

    @CircuitBreaker(name = "evenementService", fallbackMethod = "repliPlaces")
    public void reserverPlaces(Long evenementId, Long categorieId, int quantite) {
        evenementClient.modifierPlaces(evenementId, categorieId, new PlacesRequest(quantite));
    }

    @CircuitBreaker(name = "evenementService", fallbackMethod = "repliPlaces")
    public void libererPlaces(Long evenementId, Long categorieId, int quantite) {
        evenementClient.modifierPlaces(evenementId, categorieId, new PlacesRequest(-quantite));
    }

    // ----- Replis -----
    // Erreur 4xx (introuvable, places insuffisantes...) : on transmet l'erreur metier
    private EvenementDto repliEvenement(Long evenementId, FeignException.FeignClientException e) {
        throw FeignErreurs.convertir(e);
    }

    // Timeout, service arrete ou circuit ouvert : 503
    private EvenementDto repliEvenement(Long evenementId, Exception e) {
        log.warn("ms-evenement-service indisponible : {}", e.getMessage());
        throw new ServiceIndisponibleException(MESSAGE_503);
    }

    private void repliPlaces(Long evenementId, Long categorieId, int quantite, FeignException.FeignClientException e) {
        throw FeignErreurs.convertir(e);
    }

    private void repliPlaces(Long evenementId, Long categorieId, int quantite, Exception e) {
        log.warn("ms-evenement-service indisponible : {}", e.getMessage());
        throw new ServiceIndisponibleException(MESSAGE_503);
    }
}
