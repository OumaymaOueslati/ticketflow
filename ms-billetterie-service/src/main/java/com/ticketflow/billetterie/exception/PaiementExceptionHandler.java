package com.ticketflow.billetterie.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PaiementExceptionHandler {

    @ExceptionHandler(PaiementRefuseException.class)
    public ResponseEntity<ApiError> paiementRefuse(PaiementRefuseException e) {
        HttpStatus status = HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(status).body(ApiError.of(status.value(), "Paiement refuse", e.getMessage()));
    }
}
