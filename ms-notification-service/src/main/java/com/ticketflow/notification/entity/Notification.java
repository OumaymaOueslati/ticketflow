package com.ticketflow.notification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Une seule notification par reservation (evite les doublons si Kafka relivre le message)
    @Column(unique = true)
    private Long reservationId;

    private Long clientId;
    private String destinataire;

    @Enumerated(EnumType.STRING)
    private Canal canal;

    private String sujet;

    @Column(length = 2000)
    private String contenu;

    @Enumerated(EnumType.STRING)
    private StatutNotification statut;

    private String erreur;
    private int nombreEnvois;
    private LocalDateTime date;
}
