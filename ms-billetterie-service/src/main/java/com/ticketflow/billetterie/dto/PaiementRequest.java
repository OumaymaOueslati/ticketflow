package com.ticketflow.billetterie.dto;

import java.math.BigDecimal;

/** Envoye a ms-paiement-service (POST /paiements). */
public record PaiementRequest(Long reservationId, BigDecimal montant, String mode) {
}
