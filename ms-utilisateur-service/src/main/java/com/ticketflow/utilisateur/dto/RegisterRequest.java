package com.ticketflow.utilisateur.dto;

import com.ticketflow.utilisateur.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Inscription : role CLIENT par defaut, ORGANISATEUR possible. */
public record RegisterRequest(
        @NotBlank String nom,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "6 caracteres minimum") String motDePasse,
        Role role) {
}
