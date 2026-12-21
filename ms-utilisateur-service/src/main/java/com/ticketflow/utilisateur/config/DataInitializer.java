package com.ticketflow.utilisateur.config;

import com.ticketflow.utilisateur.entity.Role;
import com.ticketflow.utilisateur.entity.Utilisateur;
import com.ticketflow.utilisateur.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Comptes de test crees au demarrage (ids 1, 2, 3). */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        creer("Admin TicketFlow", "admin@ticketflow.tn", "admin123", Role.ADMINISTRATEUR);
        creer("Organisateur Demo", "organisateur@ticketflow.tn", "orga123", Role.ORGANISATEUR);
        creer("Client Demo", "client@ticketflow.tn", "client123", Role.CLIENT);
        System.out.println("Utilisateurs de test crees : admin, organisateur, client");
    }

    private void creer(String nom, String email, String motDePasse, Role role) {
        repository.save(Utilisateur.builder()
                .nom(nom)
                .email(email)
                .motDePasse(passwordEncoder.encode(motDePasse))
                .role(role)
                .build());
    }
}
