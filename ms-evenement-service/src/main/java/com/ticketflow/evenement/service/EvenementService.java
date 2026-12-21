package com.ticketflow.evenement.service;

import com.ticketflow.evenement.dto.*;
import com.ticketflow.evenement.entity.*;
import com.ticketflow.evenement.exception.RegleMetierException;
import com.ticketflow.evenement.exception.RessourceIntrouvableException;
import com.ticketflow.evenement.repository.CategoriePlacesRepository;
import com.ticketflow.evenement.repository.EvenementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvenementService {

    private final EvenementRepository evenementRepository;
    private final CategoriePlacesRepository categorieRepository;
    private final OrganisateurVerificationService organisateurVerification;

    /** Catalogue public : seulement les evenements valides, avec filtres optionnels. */
    @Transactional(readOnly = true)
    public List<EvenementDto> catalogue(String ville, LocalDate date, TypeEvenement categorie) {
        return evenementRepository.findByStatutOrderByDateAsc(StatutEvenement.VALIDE).stream()
                .filter(e -> ville == null || e.getVille().equalsIgnoreCase(ville))
                .filter(e -> date == null || e.getDate().toLocalDate().equals(date))
                .filter(e -> categorie == null || e.getCategorie() == categorie)
                .map(EvenementDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EvenementDto> enAttenteDeValidation() {
        return evenementRepository.findByStatutOrderByDateAsc(StatutEvenement.EN_ATTENTE_VALIDATION).stream()
                .map(EvenementDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EvenementDto getById(Long id) {
        return EvenementDto.from(trouver(id));
    }

    @Transactional
    public EvenementDto creer(CreerEvenementRequest request, Long organisateurId) {
        // 1. Verifier le role via ms-utilisateur-service (503 s'il ne repond pas)
        organisateurVerification.verifierOrganisateur(organisateurId);

        // 2. Creer l'evenement en attente de validation par l'administrateur
        Evenement evenement = Evenement.builder()
                .titre(request.titre())
                .lieu(request.lieu())
                .ville(request.ville())
                .date(request.date())
                .categorie(request.categorie())
                .statut(StatutEvenement.EN_ATTENTE_VALIDATION)
                .organisateurId(organisateurId)
                .build();
        for (CategorieRequest c : request.categories()) {
            evenement.ajouterCategorie(CategoriePlaces.builder()
                    .nom(c.nom())
                    .prix(c.prix())
                    .capacite(c.capacite())
                    .placesRestantes(c.capacite())
                    .build());
        }
        return EvenementDto.from(evenementRepository.save(evenement));
    }

    @Transactional
    public EvenementDto valider(Long id, ValidationRequest request) {
        if (request.decision() == StatutEvenement.EN_ATTENTE_VALIDATION) {
            throw new IllegalArgumentException("La decision doit etre VALIDE ou REFUSE");
        }
        Evenement evenement = trouver(id);
        evenement.setStatut(request.decision());
        return EvenementDto.from(evenement);
    }

    /** Reserver (quantite > 0) ou liberer (quantite < 0) des places, de facon atomique. */
    @Transactional
    public CategorieDto modifierPlaces(Long evenementId, Long categorieId, PlacesRequest request) {
        int quantite = request.quantite();
        if (quantite == 0) {
            throw new IllegalArgumentException("La quantite ne peut pas etre 0");
        }
        Evenement evenement = trouver(evenementId);
        categorieRepository.findByIdAndEvenementId(categorieId, evenementId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Categorie " + categorieId + " introuvable pour l'evenement " + evenementId));

        if (quantite > 0) {
            if (evenement.getStatut() != StatutEvenement.VALIDE) {
                throw new RegleMetierException("Cet evenement n'est pas ouvert a la reservation");
            }
            if (categorieRepository.reserver(categorieId, quantite) == 0) {
                throw new RegleMetierException("Places insuffisantes dans cette categorie");
            }
        } else if (categorieRepository.liberer(categorieId, -quantite) == 0) {
            throw new RegleMetierException("Liberation impossible : la capacite serait depassee");
        }
        return CategorieDto.from(categorieRepository.findById(categorieId).orElseThrow());
    }

    private Evenement trouver(Long id) {
        return evenementRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Evenement introuvable : id = " + id));
    }
}
