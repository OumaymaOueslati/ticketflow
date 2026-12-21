package com.ticketflow.evenement.dto;

import com.ticketflow.evenement.entity.StatutEvenement;
import jakarta.validation.constraints.NotNull;

/** Decision de l'administrateur : VALIDE ou REFUSE. */
public record ValidationRequest(@NotNull StatutEvenement decision) {
}
