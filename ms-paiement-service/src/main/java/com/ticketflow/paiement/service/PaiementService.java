package com.ticketflow.paiement.service;

import com.ticketflow.paiement.dto.PaiementDto;
import com.ticketflow.paiement.dto.PaiementRequest;
import com.ticketflow.paiement.entity.ModePaiement;
import com.ticketflow.paiement.entity.Paiement;
import com.ticketflow.paiement.entity.StatutPaiement;
import com.ticketflow.paiement.exception.RegleMetierException;
import com.ticketflow.paiement.exception.RessourceIntrouvableException;
import com.ticketflow.paiement.repository.PaiementRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaiementService {

    private final PaiementRepository repository;
    private final PrestatairePaiementSimule prestataire;
    private final MeterRegistry meterRegistry;

    @Transactional
    public PaiementDto payer(PaiementRequest request) {
        ModePaiement mode = convertirMode(request.mode());

        // Anti double paiement : si la reservation est deja payee, on renvoie le meme paiement
        var dejaPaye = repository.findFirstByReservationIdAndStatut(request.reservationId(), StatutPaiement.PAYE);
        if (dejaPaye.isPresent()) {
            log.info("Reservation {} deja payee, paiement {} renvoye", request.reservationId(), dejaPaye.get().getId());
            return PaiementDto.from(dejaPaye.get());
        }

        String motifRefus = prestataire.autoriser(request.montant(), mode);
        Paiement paiement = Paiement.builder()
                .reservationId(request.reservationId())
                .montant(request.montant())
                .mode(mode)
                .statut(motifRefus == null ? StatutPaiement.PAYE : StatutPaiement.REFUSE)
                .motif(motifRefus)
                .date(LocalDateTime.now())
                .build();
        paiement = repository.save(paiement);

        // Taux d'echec des paiements (observabilite)
        meterRegistry.counter("ticketflow.paiements.traites", "statut", paiement.getStatut().name()).increment();
        log.info("Paiement {} pour la reservation {} : {}", paiement.getId(), paiement.getReservationId(), paiement.getStatut());
        return PaiementDto.from(paiement);
    }

    @Transactional(readOnly = true)
    public PaiementDto getById(Long id) {
        return PaiementDto.from(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<PaiementDto> parReservation(Long reservationId) {
        return repository.findByReservationIdOrderByDateDesc(reservationId).stream()
                .map(PaiementDto::from)
                .toList();
    }

    // Appele par ms-billetterie lors de l'annulation d'une reservation confirmee
    @Transactional
    public PaiementDto rembourser(Long id) {
        Paiement paiement = trouver(id);
        if (paiement.getStatut() != StatutPaiement.PAYE) {
            throw new RegleMetierException("Seul un paiement PAYE peut etre rembourse (statut actuel : "
                    + paiement.getStatut() + ")");
        }
        paiement.setStatut(StatutPaiement.REMBOURSE);
        paiement.setDateRemboursement(LocalDateTime.now());
        meterRegistry.counter("ticketflow.paiements.traites", "statut", "REMBOURSE").increment();
        log.info("Paiement {} rembourse ({} DT)", paiement.getId(), paiement.getMontant());
        return PaiementDto.from(paiement);
    }

    private Paiement trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Paiement introuvable : id = " + id));
    }

    private ModePaiement convertirMode(String mode) {
        try {
            return ModePaiement.valueOf(mode.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Mode de paiement inconnu : " + mode
                    + ". Modes acceptes : " + Arrays.toString(ModePaiement.values()));
        }
    }
}
