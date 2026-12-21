package com.ticketflow.billetterie.exception;

/** 402 : le prestataire de paiement a refuse la transaction. */
public class PaiementRefuseException extends RuntimeException {
    public PaiementRefuseException(String message) {
        super(message);
    }
}
