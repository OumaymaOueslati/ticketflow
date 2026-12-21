package com.ticketflow.billetterie.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Toutes les 30 s : les reservations EN_ATTENTE depuis plus de 10 min passent EXPIREE. */
@Component
@RequiredArgsConstructor
public class ExpirationScheduler {

    private final ReservationService reservationService;

    @Scheduled(fixedDelayString = "${ticketflow.reservation.verification-ms:30000}")
    public void verifierExpirations() {
        reservationService.expirerReservationsDepassees();
    }
}
