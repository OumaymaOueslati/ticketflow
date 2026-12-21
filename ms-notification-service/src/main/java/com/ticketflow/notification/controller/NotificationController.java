package com.ticketflow.notification.controller;

import com.ticketflow.notification.dto.NotificationDto;
import com.ticketflow.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Service interne (pas de route Gateway) : consultation et renvoi des notifications. */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/{id}")
    public NotificationDto getById(@PathVariable Long id) {
        return notificationService.getById(id);
    }

    // GET /notifications?reservationId=1 ; sans parametre : toutes les notifications
    @GetMapping
    public List<NotificationDto> lister(@RequestParam(required = false) Long reservationId) {
        return reservationId == null
                ? notificationService.toutes()
                : notificationService.parReservation(reservationId);
    }

    @PostMapping("/{id}/renvoi")
    public NotificationDto renvoyer(@PathVariable Long id) {
        return notificationService.renvoyer(id);
    }
}
