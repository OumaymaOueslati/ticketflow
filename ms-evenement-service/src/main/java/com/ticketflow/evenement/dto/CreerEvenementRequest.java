package com.ticketflow.evenement.dto;

import com.ticketflow.evenement.entity.TypeEvenement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record CreerEvenementRequest(
        @NotBlank String titre,
        @NotBlank String lieu,
        @NotBlank String ville,
        @NotNull @Future LocalDateTime date,
        @NotNull TypeEvenement categorie,
        @NotEmpty(message = "au moins une categorie de places") List<@Valid CategorieRequest> categories) {
}
