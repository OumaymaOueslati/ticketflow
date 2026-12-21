package com.ticketflow.evenement.dto;

import com.ticketflow.evenement.entity.CategoriePlaces;

import java.math.BigDecimal;

public record CategorieDto(Long id, String nom, BigDecimal prix, int capacite, int placesRestantes) {

    public static CategorieDto from(CategoriePlaces c) {
        return new CategorieDto(c.getId(), c.getNom(), c.getPrix(), c.getCapacite(), c.getPlacesRestantes());
    }
}
