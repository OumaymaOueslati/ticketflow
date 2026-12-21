package com.ticketflow.utilisateur.dto;

public record AuthResponse(String token, String type, long expireDansMinutes, UtilisateurDto utilisateur) {
}
