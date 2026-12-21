package com.ticketflow.utilisateur.dto;

import com.ticketflow.utilisateur.entity.Role;
import com.ticketflow.utilisateur.entity.Utilisateur;

/** Ce qui est renvoye au client : jamais le mot de passe. */
public record UtilisateurDto(Long id, String nom, String email, Role role) {

    public static UtilisateurDto from(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getEmail(), u.getRole());
    }
}
