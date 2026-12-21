package com.ticketflow.utilisateur.service;

import com.ticketflow.utilisateur.dto.AuthResponse;
import com.ticketflow.utilisateur.dto.LoginRequest;
import com.ticketflow.utilisateur.dto.RegisterRequest;
import com.ticketflow.utilisateur.dto.UtilisateurDto;
import com.ticketflow.utilisateur.entity.Role;
import com.ticketflow.utilisateur.entity.Utilisateur;
import com.ticketflow.utilisateur.exception.AccesRefuseException;
import com.ticketflow.utilisateur.exception.RegleMetierException;
import com.ticketflow.utilisateur.repository.UtilisateurRepository;
import com.ticketflow.utilisateur.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UtilisateurDto register(RegisterRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new RegleMetierException("Un compte existe deja avec cet email");
        }
        Role role = request.role() == null ? Role.CLIENT : request.role();
        // On ne peut pas s'inscrire soi-meme comme administrateur
        if (role == Role.ADMINISTRATEUR) {
            throw new AccesRefuseException("Inscription en tant qu'administrateur interdite");
        }
        Utilisateur utilisateur = Utilisateur.builder()
                .nom(request.nom())
                .email(request.email())
                .motDePasse(passwordEncoder.encode(request.motDePasse()))
                .role(role)
                .build();
        return UtilisateurDto.from(repository.save(utilisateur));
    }

    public AuthResponse login(LoginRequest request) {
        Utilisateur utilisateur = repository.findByEmail(request.email())
                .filter(u -> passwordEncoder.matches(request.motDePasse(), u.getMotDePasse()))
                // Meme message dans les deux cas : on ne revele pas si l'email existe
                .orElseThrow(() -> new AccesRefuseException("Email ou mot de passe incorrect"));
        String token = jwtService.genererToken(utilisateur);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMinutes(), UtilisateurDto.from(utilisateur));
    }
}
