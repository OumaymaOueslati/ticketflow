package com.ticketflow.evenement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evenement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String lieu;
    private String ville;
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private TypeEvenement categorie;

    @Enumerated(EnumType.STRING)
    private StatutEvenement statut;

    // Reference vers ms-utilisateur-service (pas de relation JPA entre microservices)
    private Long organisateurId;

    @OneToMany(mappedBy = "evenement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CategoriePlaces> categories = new ArrayList<>();

    public void ajouterCategorie(CategoriePlaces categorie) {
        categorie.setEvenement(this);
        categories.add(categorie);
    }
}
