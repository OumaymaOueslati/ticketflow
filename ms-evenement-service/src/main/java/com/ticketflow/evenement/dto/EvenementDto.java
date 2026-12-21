package com.ticketflow.evenement.dto;

import com.ticketflow.evenement.entity.Evenement;
import com.ticketflow.evenement.entity.StatutEvenement;
import com.ticketflow.evenement.entity.TypeEvenement;

import java.time.LocalDateTime;
import java.util.List;

public record EvenementDto(Long id, String titre, String lieu, String ville, LocalDateTime date,
                           TypeEvenement categorie, StatutEvenement statut, Long organisateurId,
                           List<CategorieDto> categories) {

    public static EvenementDto from(Evenement e) {
        return new EvenementDto(e.getId(), e.getTitre(), e.getLieu(), e.getVille(), e.getDate(),
                e.getCategorie(), e.getStatut(), e.getOrganisateurId(),
                e.getCategories().stream().map(CategorieDto::from).toList());
    }
}
