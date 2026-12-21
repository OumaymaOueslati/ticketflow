package com.ticketflow.evenement.controller;

import com.ticketflow.evenement.dto.*;
import com.ticketflow.evenement.entity.TypeEvenement;
import com.ticketflow.evenement.service.EvenementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/evenements")
@RequiredArgsConstructor
public class EvenementController {

    private final EvenementService evenementService;

    // GET /evenements?ville=Tunis&date=2027-03-15&categorie=CONCERT (filtres optionnels)
    @GetMapping
    public List<EvenementDto> catalogue(@RequestParam(required = false) String ville,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                        @RequestParam(required = false) TypeEvenement categorie) {
        return evenementService.catalogue(ville, date, categorie);
    }

    // Liste pour l'administrateur
    @GetMapping("/en-attente")
    public List<EvenementDto> enAttente() {
        return evenementService.enAttenteDeValidation();
    }

    // Appele aussi par ms-billetterie-service (OpenFeign)
    @GetMapping("/{id}")
    public EvenementDto getById(@PathVariable Long id) {
        return evenementService.getById(id);
    }

    // X-User-Id : ajoute par la Gateway a partir du JWT de l'organisateur
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvenementDto creer(@Valid @RequestBody CreerEvenementRequest request,
                              @RequestHeader("X-User-Id") Long organisateurId) {
        return evenementService.creer(request, organisateurId);
    }

    @PutMapping("/{id}/validation")
    public EvenementDto valider(@PathVariable Long id, @Valid @RequestBody ValidationRequest request) {
        return evenementService.valider(id, request);
    }

    // Appele par ms-billetterie-service pour reserver ou liberer des places
    @PatchMapping("/{id}/categories/{catId}/places")
    public CategorieDto modifierPlaces(@PathVariable Long id, @PathVariable Long catId,
                                       @RequestBody PlacesRequest request) {
        return evenementService.modifierPlaces(id, catId, request);
    }
}
