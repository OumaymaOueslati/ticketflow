package com.ticketflow.notification.exception;

import java.time.LocalDateTime;

/** Format unique des erreurs renvoyees par l'API. */
public record ApiError(int status, String erreur, String message, LocalDateTime date) {

    public static ApiError of(int status, String erreur, String message) {
        return new ApiError(status, erreur, message, LocalDateTime.now());
    }
}
