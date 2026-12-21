package com.ticketflow.billetterie.dto;

public record ConfirmationDto(ReservationDto reservation, BilletDto billet, String message) {
}
