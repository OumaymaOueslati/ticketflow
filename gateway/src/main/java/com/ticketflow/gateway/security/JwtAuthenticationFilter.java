package com.ticketflow.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Filtre global : verifie le JWT de chaque requete avant de la router.
 * Routes publiques : /api/auth/** et la consultation du catalogue (GET /api/evenements/**).
 * Si le token est valide, on transmet l'identite au microservice
 * dans les en-tetes X-User-Id, X-User-Email et X-User-Role.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // On supprime toujours les en-tetes d'identite envoyes par le client (anti-usurpation)
        ServerHttpRequest requeteNettoyee = request.mutate()
                .headers(h -> {
                    h.remove("X-User-Id");
                    h.remove("X-User-Email");
                    h.remove("X-User-Role");
                })
                .build();

        if (estPublique(path, method)) {
            return chain.filter(exchange.mutate().request(requeteNettoyee).build());
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return erreur(exchange, HttpStatus.UNAUTHORIZED, "Token manquant : connectez-vous via /api/auth/login");
        }

        Claims claims;
        try {
            claims = jwtService.verifier(authHeader.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            return erreur(exchange, HttpStatus.UNAUTHORIZED, "Token invalide ou expire");
        }

        String role = claims.get("role", String.class);
        if (!roleAutorise(path, method, role)) {
            return erreur(exchange, HttpStatus.FORBIDDEN, "Acces refuse pour le role " + role);
        }

        ServerHttpRequest requeteAvecIdentite = requeteNettoyee.mutate()
                .header("X-User-Id", claims.getSubject())
                .header("X-User-Email", claims.get("email", String.class))
                .header("X-User-Role", role)
                .build();
        return chain.filter(exchange.mutate().request(requeteAvecIdentite).build());
    }

    private boolean estPublique(String path, HttpMethod method) {
        boolean catalogue = HttpMethod.GET.equals(method) && path.startsWith("/api/evenements")
                && !path.startsWith("/api/evenements/en-attente");
        return path.startsWith("/api/auth/") || catalogue;
    }

    // Regles de role verifiees a l'entree du systeme
    private boolean roleAutorise(String path, HttpMethod method, String role) {
        if (path.matches("/api/evenements/\\d+/validation")) {
            return "ADMINISTRATEUR".equals(role);
        }
        if (HttpMethod.POST.equals(method) && path.equals("/api/evenements")) {
            return "ORGANISATEUR".equals(role) || "ADMINISTRATEUR".equals(role);
        }
        if (path.equals("/api/reservations/statistiques") || path.startsWith("/api/evenements/en-attente")) {
            return "ADMINISTRATEUR".equals(role);
        }
        return true;
    }

    private Mono<Void> erreur(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":" + status.value() + ",\"erreur\":\"" + status.getReasonPhrase()
                + "\",\"message\":\"" + message + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    // Avant le routage
    @Override
    public int getOrder() {
        return -1;
    }
}
