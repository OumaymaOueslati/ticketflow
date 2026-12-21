package com.ticketflow.paiement.entity;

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
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference vers la reservation de ms-billetterie-service
    private Long reservationId;

    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private ModePaiement mode;

    @Enumerated(EnumType.STRING)
    private StatutPaiement statut;

    // Raison du refus (null si le paiement est accepte)
    private String motif;

    private LocalDateTime date;
    private LocalDateTime dateRemboursement;
}
