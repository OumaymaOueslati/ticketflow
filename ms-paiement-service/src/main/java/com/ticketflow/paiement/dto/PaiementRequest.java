package com.ticketflow.paiement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaiementRequest(
        @NotNull Long reservationId,
        @NotNull @Positive BigDecimal montant,
        @NotBlank String mode) {
}
