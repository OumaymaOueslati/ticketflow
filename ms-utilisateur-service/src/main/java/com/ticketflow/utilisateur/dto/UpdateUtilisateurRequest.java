package com.ticketflow.utilisateur.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** Champs modifiables ; un champ null n'est pas modifie. */
public record UpdateUtilisateurRequest(
        String nom,
        @Email String email,
        @Size(min = 6, message = "6 caracteres minimum") String motDePasse) {
}
