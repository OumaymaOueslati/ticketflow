package com.ticketflow.billetterie.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Publie ReservationConfirmee sur Kafka APRES le commit en base.
 * Une panne de Kafka ou de ms-notification ne bloque jamais la reservation :
 * toutes les erreurs sont seulement journalisees.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationEventPublisher {

    private final KafkaTemplate<String, ReservationConfirmeeEvent> kafkaTemplate;

    @Value("${ticketflow.kafka.topic:reservations}")
    private String topic;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(ReservationConfirmeeEvent event) {
        try {
            kafkaTemplate.send(topic, String.valueOf(event.reservationId()), event)
                    .whenComplete((resultat, erreur) -> {
                        if (erreur != null) {
                            log.error("Echec d'envoi Kafka pour la reservation {} : {}",
                                    event.reservationId(), erreur.getMessage());
                        } else {
                            log.info("ReservationConfirmee publiee pour la reservation {}", event.reservationId());
                        }
                    });
        } catch (Exception e) {
            log.error("Kafka indisponible, notification non envoyee pour la reservation {} : {}",
                    event.reservationId(), e.getMessage());
        }
    }
}
