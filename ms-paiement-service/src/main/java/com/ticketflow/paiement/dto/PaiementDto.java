package com.ticketflow.paiement.dto;

import com.ticketflow.paiement.entity.ModePaiement;
import com.ticketflow.paiement.entity.Paiement;
import com.ticketflow.paiement.entity.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementDto(Long id, Long reservationId, BigDecimal montant, ModePaiement mode,
                          StatutPaiement statut, String motif, LocalDateTime date,
                          LocalDateTime dateRemboursement) {

    public static PaiementDto from(Paiement p) {
        return new PaiementDto(p.getId(), p.getReservationId(), p.getMontant(), p.getMode(),
                p.getStatut(), p.getMotif(), p.getDate(), p.getDateRemboursement());
    }
}
