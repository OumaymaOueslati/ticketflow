package com.ticketflow.billetterie.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/** DTO recu de ms-evenement-service via OpenFeign. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EvenementDto(Long id, String titre, String ville, String statut, List<Categorie> categories) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Categorie(Long id, String nom, BigDecimal prix, int placesRestantes) {
    }
}
