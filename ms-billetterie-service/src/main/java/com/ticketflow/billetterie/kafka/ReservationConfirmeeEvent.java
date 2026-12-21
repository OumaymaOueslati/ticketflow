package com.ticketflow.billetterie.kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Evenement publie sur Kafka (topic "reservations") quand une reservation est confirmee. */
public record ReservationConfirmeeEvent(Long reservationId, Long clientId, String emailClient,
                                        Long evenementId, String evenementTitre, String categorieNom,
                                        int quantite, BigDecimal montant, String codeQR,
                                        LocalDateTime dateConfirmation) {
}
