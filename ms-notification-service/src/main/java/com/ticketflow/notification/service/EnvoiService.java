package com.ticketflow.notification.service;

import com.ticketflow.notification.entity.Canal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Envoi simule de l'e-mail ou du SMS (affiche dans la console).
 * Pour un vrai envoi, on remplacerait par JavaMailSender (e-mail) ou une API SMS.
 */
@Slf4j
@Service
public class EnvoiService {

    public void envoyer(Canal canal, String destinataire, String sujet, String contenu) {
        if (destinataire == null || destinataire.isBlank()) {
            throw new IllegalStateException("Aucun destinataire pour cette notification");
        }
        log.info("""

                ===== [{} SIMULE] =====
                A      : {}
                Sujet  : {}
                {}
                =========================""", canal, destinataire, sujet, contenu);
    }
}
