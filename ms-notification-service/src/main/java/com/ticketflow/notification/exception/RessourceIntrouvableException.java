package com.ticketflow.notification.exception;

/** 404 : l'element demande n'existe pas. */
public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
