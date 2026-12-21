package com.ticketflow.notification.exception;

/** 409 : la demande est contraire a une regle metier (ex. places insuffisantes). */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
