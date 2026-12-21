package com.ticketflow.billetterie.dto;

import java.math.BigDecimal;

/** Suivi des ventes pour l'administrateur. */
public record StatistiquesDto(long totalReservations, long confirmees, long enAttente, long annulees,
                              long expirees, long billetsVendus, BigDecimal chiffreAffaires) {
}
