package com.ticketflow.billetterie.service;

import com.ticketflow.billetterie.client.FeignErreurs;
import com.ticketflow.billetterie.client.PaiementClient;
import com.ticketflow.billetterie.dto.PaiementDto;
import com.ticketflow.billetterie.dto.PaiementRequest;
import com.ticketflow.billetterie.exception.ServiceIndisponibleException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Appels vers ms-paiement-service proteges par le Circuit Breaker "paiementService" (diagramme 8.3). */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaiementServiceClient {

    private final PaiementClient paiementClient;

    @CircuitBreaker(name = "paiementService", fallbackMethod = "repliPaiement")
    public PaiementDto payer(PaiementRequest request) {
        return paiementClient.payer(request);
    }

    @CircuitBreaker(name = "paiementService", fallbackMethod = "repliRemboursement")
    public PaiementDto rembourser(Long paiementId) {
        return paiementClient.rembourser(paiementId);
    }

    private PaiementDto repliPaiement(PaiementRequest request, FeignException.FeignClientException e) {
        throw FeignErreurs.convertir(e);
    }

    // La reservation reste EN_ATTENTE : le client peut reessayer avant l'expiration
    private PaiementDto repliPaiement(PaiementRequest request, Exception e) {
        log.warn("ms-paiement-service indisponible : {}", e.getMessage());
        throw new ServiceIndisponibleException("Paiement indisponible, reservation conservee 10 min");
    }

    private PaiementDto repliRemboursement(Long paiementId, FeignException.FeignClientException e) {
        throw FeignErreurs.convertir(e);
    }

    private PaiementDto repliRemboursement(Long paiementId, Exception e) {
        log.warn("ms-paiement-service indisponible : {}", e.getMessage());
        throw new ServiceIndisponibleException("Remboursement impossible pour le moment, reessayez plus tard");
    }
}
