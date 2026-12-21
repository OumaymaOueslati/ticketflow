package com.ticketflow.billetterie.dto;

import java.time.LocalDateTime;

/** qrCodeImage : image PNG en base64, affichable directement dans une balise <img>. */
public record BilletDto(Long id, Long reservationId, String evenementTitre, String categorieNom,
                        int quantite, String codeQR, LocalDateTime dateEmission, String qrCodeImage) {
}
