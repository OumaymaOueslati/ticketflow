package com.ticketflow.billetterie.dto;

import jakarta.validation.constraints.NotBlank;

/** Mode de paiement : CARTE, E_DINAR ou PAYPAL. */
public record PaiementReservationRequest(@NotBlank String mode) {
}
