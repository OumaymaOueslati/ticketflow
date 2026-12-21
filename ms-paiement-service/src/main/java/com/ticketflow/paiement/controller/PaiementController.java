package com.ticketflow.paiement.controller;

import com.ticketflow.paiement.dto.PaiementDto;
import com.ticketflow.paiement.dto.PaiementRequest;
import com.ticketflow.paiement.service.PaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Service interne : appele seulement par ms-billetterie-service (pas de route Gateway). */
@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final PaiementService paiementService;

    // 201 dans tous les cas : le statut (PAYE ou REFUSE) est dans la reponse
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaiementDto payer(@Valid @RequestBody PaiementRequest request) {
        return paiementService.payer(request);
    }

    @GetMapping("/{id}")
    public PaiementDto getById(@PathVariable Long id) {
        return paiementService.getById(id);
    }

    // GET /paiements?reservationId=1 : historique des tentatives
    @GetMapping
    public List<PaiementDto> parReservation(@RequestParam Long reservationId) {
        return paiementService.parReservation(reservationId);
    }

    @PostMapping("/{id}/remboursement")
    public PaiementDto rembourser(@PathVariable Long id) {
        return paiementService.rembourser(id);
    }
}
