package com.ticketflow.billetterie.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreerReservationRequest(
        @NotNull Long evenementId,
        @NotNull Long categorieId,
        @Min(1) @Max(value = 10, message = "10 billets maximum par reservation") int quantite) {
}
