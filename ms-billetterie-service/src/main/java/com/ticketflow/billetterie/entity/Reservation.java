package com.ticketflow.billetterie.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // References vers les autres microservices (pas de relation JPA)
    private Long clientId;
    private String emailClient;
    private Long evenementId;
    private Long categorieId;

    // Copie pour l'affichage et la notification
    private String evenementTitre;
    private String categorieNom;

    private int quantite;
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private StatutReservation statut;

    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private Long paiementId;

    // false tant que les places d'une reservation annulee/expiree n'ont pas ete rendues a ms-evenement
    @Builder.Default
    private boolean placesLiberees = false;
}
