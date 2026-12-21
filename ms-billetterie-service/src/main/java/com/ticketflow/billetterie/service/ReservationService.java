package com.ticketflow.billetterie.service;

import com.ticketflow.billetterie.dto.*;
import com.ticketflow.billetterie.entity.Billet;
import com.ticketflow.billetterie.entity.Reservation;
import com.ticketflow.billetterie.entity.StatutReservation;
import com.ticketflow.billetterie.exception.*;
import com.ticketflow.billetterie.kafka.ReservationConfirmeeEvent;
import com.ticketflow.billetterie.repository.BilletRepository;
import com.ticketflow.billetterie.repository.ReservationRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BilletRepository billetRepository;
    private final EvenementServiceClient evenementService;
    private final PaiementServiceClient paiementService;
    private final QrCodeService qrCodeService;
    private final ApplicationEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;

    @Value("${ticketflow.reservation.delai-expiration-minutes:10}")
    private long delaiExpirationMinutes;

    // ================= 1. Reserver (diagramme 8.1) =================
    @Transactional
    public ReservationDto creer(CreerReservationRequest request, Long clientId, String emailClient) {
        // Verifier l'evenement et la categorie (503 si ms-evenement ne repond pas en 2 s)
        EvenementDto evenement = evenementService.getEvenement(request.evenementId());
        if (!"VALIDE".equals(evenement.statut())) {
            throw new RegleMetierException("Cet evenement n'est pas ouvert a la reservation");
        }
        EvenementDto.Categorie categorie = evenement.categories().stream()
                .filter(c -> c.id().equals(request.categorieId()))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Categorie de places introuvable"));

        // Decrement atomique dans ms-evenement (409 si places insuffisantes)
        evenementService.reserverPlaces(evenement.id(), categorie.id(), request.quantite());

        LocalDateTime maintenant = LocalDateTime.now();
        Reservation reservation = Reservation.builder()
                .clientId(clientId)
                .emailClient(emailClient)
                .evenementId(evenement.id())
                .categorieId(categorie.id())
                .evenementTitre(evenement.titre())
                .categorieNom(categorie.nom())
                .quantite(request.quantite())
                .montant(categorie.prix().multiply(BigDecimal.valueOf(request.quantite())))
                .statut(StatutReservation.EN_ATTENTE)
                .dateCreation(maintenant)
                .dateExpiration(maintenant.plusMinutes(delaiExpirationMinutes))
                .build();
        reservation = reservationRepository.save(reservation);
        meterRegistry.counter("ticketflow.reservations", "etape", "creee").increment();
        return ReservationDto.from(reservation);
    }

    // ================= 2. Payer (diagramme 8.3) =================
    // noRollbackFor : l'expiration enregistree juste avant l'erreur doit etre conservee
    @Transactional(noRollbackFor = {PaiementRefuseException.class, RegleMetierException.class})
    public ConfirmationDto payer(Long reservationId, PaiementReservationRequest request, Long clientId) {
        Reservation reservation = trouverPourClient(reservationId, clientId, null);

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new RegleMetierException("Seule une reservation EN_ATTENTE peut etre payee (statut actuel : "
                    + reservation.getStatut() + ")");
        }
        if (LocalDateTime.now().isAfter(reservation.getDateExpiration())) {
            expirer(reservation);
            throw new RegleMetierException("Reservation expiree : les places ont ete liberees");
        }

        PaiementDto paiement;
        try {
            paiement = paiementService.payer(new PaiementRequest(
                    reservation.getId(), reservation.getMontant(), request.mode()));
        } catch (ServiceIndisponibleException e) {
            // La reservation reste EN_ATTENTE jusqu'a son expiration (10 min)
            meterRegistry.counter("ticketflow.paiements", "resultat", "indisponible").increment();
            throw e;
        }

        if (!paiement.estPaye()) {
            meterRegistry.counter("ticketflow.paiements", "resultat", "refuse").increment();
            throw new PaiementRefuseException("Paiement refuse : " + paiement.motif()
                    + ". Vous pouvez reessayer avant l'expiration de la reservation.");
        }
        meterRegistry.counter("ticketflow.paiements", "resultat", "succes").increment();

        // Paiement accepte : reservation confirmee et billet emis
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setPaiementId(paiement.id());
        Billet billet = billetRepository.save(Billet.builder()
                .reservationId(reservation.getId())
                .codeQR("TF-" + reservation.getId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .dateEmission(LocalDateTime.now())
                .build());
        meterRegistry.counter("ticketflow.reservations", "etape", "confirmee").increment();

        // Envoye sur Kafka apres le commit (ne bloque jamais la reservation)
        eventPublisher.publishEvent(new ReservationConfirmeeEvent(
                reservation.getId(), reservation.getClientId(), reservation.getEmailClient(),
                reservation.getEvenementId(), reservation.getEvenementTitre(), reservation.getCategorieNom(),
                reservation.getQuantite(), reservation.getMontant(), billet.getCodeQR(), LocalDateTime.now()));

        return new ConfirmationDto(ReservationDto.from(reservation), toBilletDto(billet, reservation),
                "Reservation confirmee, votre billet vous sera envoye par e-mail");
    }

    // ================= 3. Annuler =================
    @Transactional
    public ReservationDto annuler(Long reservationId, Long clientId, String role) {
        Reservation reservation = trouverPourClient(reservationId, clientId, role);
        StatutReservation statut = reservation.getStatut();
        if (statut != StatutReservation.EN_ATTENTE && statut != StatutReservation.CONFIRMEE) {
            throw new RegleMetierException("Cette reservation est deja " + statut);
        }
        // Reservation payee : on rembourse d'abord (si le paiement est indisponible, rien n'est annule)
        if (statut == StatutReservation.CONFIRMEE && reservation.getPaiementId() != null) {
            paiementService.rembourser(reservation.getPaiementId());
        }
        reservation.setStatut(StatutReservation.ANNULEE);
        rendrePlaces(reservation);
        meterRegistry.counter("ticketflow.reservations", "etape", "annulee").increment();
        return ReservationDto.from(reservation);
    }

    // ================= 4. Consulter =================
    @Transactional(readOnly = true)
    public List<ReservationDto> lister(Long clientId, String role) {
        List<Reservation> reservations = "ADMINISTRATEUR".equals(role)
                ? reservationRepository.findAll()
                : reservationRepository.findByClientIdOrderByDateCreationDesc(clientId);
        return reservations.stream().map(ReservationDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ReservationDto getById(Long reservationId, Long clientId, String role) {
        return ReservationDto.from(trouverPourClient(reservationId, clientId, role));
    }

    @Transactional(readOnly = true)
    public BilletDto getBillet(Long reservationId, Long clientId, String role) {
        Reservation reservation = trouverPourClient(reservationId, clientId, role);
        Billet billet = billetRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Aucun billet : la reservation n'est pas encore confirmee"));
        return toBilletDto(billet, reservation);
    }

    @Transactional(readOnly = true)
    public byte[] getQrCodePng(Long reservationId, Long clientId, String role) {
        return qrCodeService.genererPng(getBillet(reservationId, clientId, role).codeQR());
    }

    @Transactional(readOnly = true)
    public StatistiquesDto statistiques() {
        Long billetsVendus = reservationRepository.billetsVendus();
        BigDecimal chiffreAffaires = reservationRepository.chiffreAffaires();
        return new StatistiquesDto(
                reservationRepository.count(),
                reservationRepository.countByStatut(StatutReservation.CONFIRMEE),
                reservationRepository.countByStatut(StatutReservation.EN_ATTENTE),
                reservationRepository.countByStatut(StatutReservation.ANNULEE),
                reservationRepository.countByStatut(StatutReservation.EXPIREE),
                billetsVendus == null ? 0 : billetsVendus,
                chiffreAffaires == null ? BigDecimal.ZERO : chiffreAffaires);
    }

    // ================= 5. Expiration (appele par ExpirationScheduler) =================
    @Transactional
    public void expirerReservationsDepassees() {
        List<Reservation> depassees = reservationRepository
                .findByStatutAndDateExpirationBefore(StatutReservation.EN_ATTENTE, LocalDateTime.now());
        depassees.forEach(this::expirer);
        if (!depassees.isEmpty()) {
            log.info("{} reservation(s) expiree(s), places liberees", depassees.size());
        }
        // Nouvelle tentative pour les places pas encore rendues (ms-evenement etait en panne)
        reservationRepository.findByStatutInAndPlacesLibereesFalse(
                List.of(StatutReservation.ANNULEE, StatutReservation.EXPIREE)).forEach(this::rendrePlaces);
    }

    private void expirer(Reservation reservation) {
        reservation.setStatut(StatutReservation.EXPIREE);
        rendrePlaces(reservation);
        meterRegistry.counter("ticketflow.reservations", "etape", "expiree").increment();
    }

    // Si ms-evenement est en panne, placesLiberees reste false et le scheduler reessaiera
    private void rendrePlaces(Reservation reservation) {
        try {
            evenementService.libererPlaces(reservation.getEvenementId(), reservation.getCategorieId(),
                    reservation.getQuantite());
            reservation.setPlacesLiberees(true);
        } catch (ServiceIndisponibleException e) {
            log.warn("Places de la reservation {} non liberees, nouvelle tentative plus tard", reservation.getId());
        } catch (RegleMetierException e) {
            // Deja rendues ou capacite atteinte : on ne reessaie pas
            log.warn("Liberation ignoree pour la reservation {} : {}", reservation.getId(), e.getMessage());
            reservation.setPlacesLiberees(true);
        }
    }

    // ================= Utilitaires =================
    // Un client ne voit que ses reservations ; l'administrateur voit tout
    private Reservation trouverPourClient(Long reservationId, Long clientId, String role) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RessourceIntrouvableException("Reservation introuvable : id = " + reservationId));
        if (!reservation.getClientId().equals(clientId) && !"ADMINISTRATEUR".equals(role)) {
            throw new AccesRefuseException("Cette reservation ne vous appartient pas");
        }
        return reservation;
    }

    private BilletDto toBilletDto(Billet billet, Reservation reservation) {
        return new BilletDto(billet.getId(), reservation.getId(), reservation.getEvenementTitre(),
                reservation.getCategorieNom(), reservation.getQuantite(), billet.getCodeQR(),
                billet.getDateEmission(), qrCodeService.genererBase64(billet.getCodeQR()));
    }
}
