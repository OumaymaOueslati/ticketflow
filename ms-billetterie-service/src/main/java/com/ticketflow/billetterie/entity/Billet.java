package com.ticketflow.billetterie.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Billet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long reservationId;

    // Code unique encode dans le QR code (controle a l'entree)
    @Column(unique = true)
    private String codeQR;

    private LocalDateTime dateEmission;
}
