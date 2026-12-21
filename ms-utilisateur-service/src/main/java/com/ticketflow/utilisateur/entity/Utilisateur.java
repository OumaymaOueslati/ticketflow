package com.ticketflow.utilisateur.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(unique = true, nullable = false)
    private String email;

    // Toujours stocke hache avec BCrypt, jamais en clair
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    private Role role;
}
