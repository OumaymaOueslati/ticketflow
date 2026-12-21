package com.ticketflow.evenement.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** DTO recu de ms-utilisateur-service via OpenFeign. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilisateurDto(Long id, String nom, String email, String role) {
}
