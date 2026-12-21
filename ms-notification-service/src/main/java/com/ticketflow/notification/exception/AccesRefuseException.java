package com.ticketflow.notification.exception;

/** 403 : l'utilisateur n'a pas le droit de faire cette action. */
public class AccesRefuseException extends RuntimeException {
    public AccesRefuseException(String message) {
        super(message);
    }
}
