package com.ticketflow.utilisateur.controller;

import com.ticketflow.utilisateur.dto.AuthResponse;
import com.ticketflow.utilisateur.dto.LoginRequest;
import com.ticketflow.utilisateur.dto.RegisterRequest;
import com.ticketflow.utilisateur.dto.UtilisateurDto;
import com.ticketflow.utilisateur.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDto register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
