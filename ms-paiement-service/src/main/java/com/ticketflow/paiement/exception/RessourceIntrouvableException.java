package com.ticketflow.paiement.exception;

/** 404 : l'element demande n'existe pas. */
public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
