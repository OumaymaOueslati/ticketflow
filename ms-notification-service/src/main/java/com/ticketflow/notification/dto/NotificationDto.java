package com.ticketflow.notification.dto;

import com.ticketflow.notification.entity.Canal;
import com.ticketflow.notification.entity.Notification;
import com.ticketflow.notification.entity.StatutNotification;

import java.time.LocalDateTime;

public record NotificationDto(Long id, Long reservationId, String destinataire, Canal canal, String sujet,
                              String contenu, StatutNotification statut, String erreur,
                              int nombreEnvois, LocalDateTime date) {

    public static NotificationDto from(Notification n) {
        return new NotificationDto(n.getId(), n.getReservationId(), n.getDestinataire(), n.getCanal(),
                n.getSujet(), n.getContenu(), n.getStatut(), n.getErreur(), n.getNombreEnvois(), n.getDate());
    }
}
