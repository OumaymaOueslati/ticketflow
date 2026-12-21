package com.ticketflow.billetterie.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Reponse de ms-paiement-service : statut PAYE, REFUSE ou REMBOURSE. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaiementDto(Long id, Long reservationId, BigDecimal montant, String statut, String motif) {

    public boolean estPaye() {
        return "PAYE".equals(statut);
    }
}
