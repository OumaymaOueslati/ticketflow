package com.ticketflow.billetterie.dto;

import com.ticketflow.billetterie.entity.Reservation;
import com.ticketflow.billetterie.entity.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationDto(Long id, Long clientId, Long evenementId, String evenementTitre,
                             Long categorieId, String categorieNom, int quantite, BigDecimal montant,
                             StatutReservation statut, LocalDateTime dateCreation, LocalDateTime dateExpiration) {

    public static ReservationDto from(Reservation r) {
        return new ReservationDto(r.getId(), r.getClientId(), r.getEvenementId(), r.getEvenementTitre(),
                r.getCategorieId(), r.getCategorieNom(), r.getQuantite(), r.getMontant(),
                r.getStatut(), r.getDateCreation(), r.getDateExpiration());
    }
}
