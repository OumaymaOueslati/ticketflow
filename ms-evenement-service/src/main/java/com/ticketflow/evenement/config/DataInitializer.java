package com.ticketflow.evenement.config;

import com.ticketflow.evenement.entity.*;
import com.ticketflow.evenement.repository.EvenementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Evenements de demonstration (organisateur id = 2 dans ms-utilisateur-service). */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EvenementRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        Evenement concert = evenement("Concert Mohamed Ali Ben Jemaa", "Theatre de Carthage", "Tunis",
                LocalDateTime.of(2027, 7, 20, 21, 0), TypeEvenement.CONCERT, StatutEvenement.VALIDE);
        concert.ajouterCategorie(categorie("VIP", "150", 50));
        concert.ajouterCategorie(categorie("Standard", "60", 500));

        Evenement match = evenement("Derby EST - CA", "Stade Hammadi Agrebi", "Tunis",
                LocalDateTime.of(2027, 3, 14, 15, 0), TypeEvenement.MATCH, StatutEvenement.VALIDE);
        match.ajouterCategorie(categorie("Tribune", "40", 2));   // 2 places : pour tester la survente
        match.ajouterCategorie(categorie("Virage", "15", 1000));

        Evenement festival = evenement("Festival de Hammamet", "Centre culturel", "Hammamet",
                LocalDateTime.of(2027, 8, 5, 20, 30), TypeEvenement.FESTIVAL, StatutEvenement.EN_ATTENTE_VALIDATION);
        festival.ajouterCategorie(categorie("Pass soiree", "35", 300));

        repository.save(concert);
        repository.save(match);
        repository.save(festival);
        System.out.println("Evenements de demonstration crees");
    }

    private Evenement evenement(String titre, String lieu, String ville, LocalDateTime date,
                                TypeEvenement type, StatutEvenement statut) {
        return Evenement.builder().titre(titre).lieu(lieu).ville(ville).date(date)
                .categorie(type).statut(statut).organisateurId(2L).build();
    }

    private CategoriePlaces categorie(String nom, String prix, int capacite) {
        return CategoriePlaces.builder().nom(nom).prix(new BigDecimal(prix))
                .capacite(capacite).placesRestantes(capacite).build();
    }
}
