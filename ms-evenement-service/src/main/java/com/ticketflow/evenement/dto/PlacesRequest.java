package com.ticketflow.evenement.dto;

/**
 * quantite > 0 : reserver des places (decrementer).
 * quantite < 0 : liberer des places (annulation ou expiration).
 */
public record PlacesRequest(int quantite) {
}
