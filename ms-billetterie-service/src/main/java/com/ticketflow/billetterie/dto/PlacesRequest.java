package com.ticketflow.billetterie.dto;

/** Envoye a ms-evenement : quantite > 0 reserve, quantite < 0 libere. */
public record PlacesRequest(int quantite) {
}
