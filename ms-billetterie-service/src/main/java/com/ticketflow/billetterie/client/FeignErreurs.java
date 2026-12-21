package com.ticketflow.billetterie.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketflow.billetterie.exception.RegleMetierException;
import com.ticketflow.billetterie.exception.RessourceIntrouvableException;
import feign.FeignException;

/** Convertit une erreur 4xx recue d'un autre service en exception metier de ce service. */
public final class FeignErreurs {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private FeignErreurs() {
    }

    public static RuntimeException convertir(FeignException.FeignClientException e) {
        String message = lireMessage(e);
        if (e.status() == 404) {
            return new RessourceIntrouvableException(message);
        }
        return new RegleMetierException(message);
    }

    // Recupere le champ "message" du JSON d'erreur renvoye par l'autre service
    private static String lireMessage(FeignException e) {
        try {
            JsonNode json = MAPPER.readTree(e.contentUTF8());
            if (json != null && json.hasNonNull("message")) {
                return json.get("message").asText();
            }
        } catch (Exception ignored) {
            // corps vide ou non JSON
        }
        return "Erreur " + e.status() + " du service appele";
    }
}
