package com.ticketflow.utilisateur.controller;

import com.ticketflow.utilisateur.dto.UpdateUtilisateurRequest;
import com.ticketflow.utilisateur.dto.UtilisateurDto;
import com.ticketflow.utilisateur.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    // Appele aussi par ms-evenement-service (OpenFeign) pour verifier le role
    @GetMapping("/{id}")
    public UtilisateurDto getById(@PathVariable Long id) {
        return utilisateurService.getById(id);
    }

    // X-User-Id / X-User-Role : ajoutes par la Gateway a partir du JWT
    @PutMapping("/{id}")
    public UtilisateurDto update(@PathVariable Long id,
                                 @Valid @RequestBody UpdateUtilisateurRequest request,
                                 @RequestHeader("X-User-Id") Long userId,
                                 @RequestHeader("X-User-Role") String role) {
        return utilisateurService.update(id, request, userId, role);
    }
}
