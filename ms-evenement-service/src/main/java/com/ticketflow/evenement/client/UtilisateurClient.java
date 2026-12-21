package com.ticketflow.evenement.client;

import com.ticketflow.evenement.dto.UtilisateurDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Appel synchrone vers ms-utilisateur-service (adresse fournie par Eureka). */
@FeignClient(name = "ms-utilisateur-service")
public interface UtilisateurClient {

    @GetMapping("/utilisateurs/{id}")
    UtilisateurDto getUtilisateur(@PathVariable("id") Long id);
}
