package com.ticketflow.billetterie.controller;

import com.ticketflow.billetterie.dto.*;
import com.ticketflow.billetterie.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Les en-tetes X-User-* sont ajoutes par la Gateway a partir du JWT :
 * le client ne peut donc agir que sur ses propres reservations.
 */
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto creer(@Valid @RequestBody CreerReservationRequest request,
                                @RequestHeader("X-User-Id") Long clientId,
                                @RequestHeader(value = "X-User-Email", required = false) String email) {
        return reservationService.creer(request, clientId, email);
    }

    @GetMapping
    public List<ReservationDto> lister(@RequestHeader("X-User-Id") Long clientId,
                                       @RequestHeader(value = "X-User-Role", required = false) String role) {
        return reservationService.lister(clientId, role);
    }

    // Suivi des ventes (administrateur, verifie a la Gateway)
    @GetMapping("/statistiques")
    public StatistiquesDto statistiques() {
        return reservationService.statistiques();
    }

    @GetMapping("/{id}")
    public ReservationDto getById(@PathVariable Long id,
                                  @RequestHeader("X-User-Id") Long clientId,
                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        return reservationService.getById(id, clientId, role);
    }

    @PostMapping("/{id}/paiement")
    public ConfirmationDto payer(@PathVariable Long id,
                                 @Valid @RequestBody PaiementReservationRequest request,
                                 @RequestHeader("X-User-Id") Long clientId) {
        return reservationService.payer(id, request, clientId);
    }

    @DeleteMapping("/{id}")
    public ReservationDto annuler(@PathVariable Long id,
                                  @RequestHeader("X-User-Id") Long clientId,
                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        return reservationService.annuler(id, clientId, role);
    }

    @GetMapping("/{id}/billet")
    public BilletDto billet(@PathVariable Long id,
                            @RequestHeader("X-User-Id") Long clientId,
                            @RequestHeader(value = "X-User-Role", required = false) String role) {
        return reservationService.getBillet(id, clientId, role);
    }

    // Image du QR code seule (s'affiche directement dans le navigateur ou le client HTTP)
    @GetMapping(value = "/{id}/billet/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qrCode(@PathVariable Long id,
                         @RequestHeader("X-User-Id") Long clientId,
                         @RequestHeader(value = "X-User-Role", required = false) String role) {
        return reservationService.getQrCodePng(id, clientId, role);
    }
}
