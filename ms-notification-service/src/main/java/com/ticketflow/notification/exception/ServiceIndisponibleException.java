package com.ticketflow.notification.exception;

/** 503 : un service appele ne repond pas (renvoyee par les fallbacks du Circuit Breaker). */
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
