package com.ticketflow.notification.kafka;

import com.ticketflow.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Consommateur Kafka : communication asynchrone, aucun appel synchrone vers billetterie. */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationConfirmeeListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = "${ticketflow.kafka.topic:reservations}", groupId = "ms-notification-service")
    public void onReservationConfirmee(ReservationConfirmeeEvent event) {
        log.info("ReservationConfirmee recue pour la reservation {}", event.reservationId());
        notificationService.notifierConfirmation(event);
    }
}
