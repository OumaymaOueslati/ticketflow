package com.ticketflow.notification.kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Message recu sur le topic "reservations" (publie par ms-billetterie-service).
 * Copie locale du contrat : les deux microservices ne partagent pas de code.
 */
public record ReservationConfirmeeEvent(Long reservationId, Long clientId, String emailClient,
                                        Long evenementId, String evenementTitre, String categorieNom,
                                        int quantite, BigDecimal montant, String codeQR,
                                        LocalDateTime dateConfirmation) {
}
