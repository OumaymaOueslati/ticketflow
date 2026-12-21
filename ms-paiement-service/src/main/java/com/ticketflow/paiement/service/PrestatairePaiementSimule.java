package com.ticketflow.paiement.service;

import com.ticketflow.paiement.entity.ModePaiement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Simule le systeme de paiement externe (acteur du cahier des charges).
 * Regles : refus si le montant depasse le plafond.
 * Les valeurs viennent du Config Server et se changent a chaud (POST /actuator/refresh) :
 * delai-ms=3000 permet par exemple de tester le timeout et le Circuit Breaker de ms-billetterie.
 */
@Slf4j
@Component
@RefreshScope
public class PrestatairePaiementSimule {

    @Value("${ticketflow.paiement.plafond:2000}")
    private BigDecimal plafond;

    @Value("${ticketflow.paiement.delai-ms:0}")
    private long delaiMs;

    /** Renvoie null si la transaction est acceptee, sinon le motif du refus. */
    public String autoriser(BigDecimal montant, ModePaiement mode) {
        simulerDelai();
        if (montant.compareTo(plafond) > 0) {
            return "Plafond de " + plafond + " DT depasse";
        }
        log.info("[PRESTATAIRE SIMULE] Transaction de {} DT acceptee ({})", montant, mode);
        return null;
    }

    private void simulerDelai() {
        if (delaiMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delaiMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
