package com.ticketflow.notification.service;

import com.ticketflow.notification.dto.NotificationDto;
import com.ticketflow.notification.entity.Canal;
import com.ticketflow.notification.entity.Notification;
import com.ticketflow.notification.entity.StatutNotification;
import com.ticketflow.notification.exception.RessourceIntrouvableException;
import com.ticketflow.notification.kafka.ReservationConfirmeeEvent;
import com.ticketflow.notification.repository.NotificationRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final EnvoiService envoiService;
    private final MeterRegistry meterRegistry;

    /** Appele par le consommateur Kafka a chaque reservation confirmee. */
    @Transactional
    public void notifierConfirmation(ReservationConfirmeeEvent event) {
        // Kafka peut livrer deux fois le meme message : on ne notifie qu'une fois
        if (repository.existsByReservationId(event.reservationId())) {
            log.info("Notification deja envoyee pour la reservation {}, message ignore", event.reservationId());
            return;
        }
        Notification notification = Notification.builder()
                .reservationId(event.reservationId())
                .clientId(event.clientId())
                .destinataire(event.emailClient())
                .canal(Canal.EMAIL)
                .sujet("TicketFlow - Confirmation de votre reservation n°" + event.reservationId())
                .contenu(construireContenu(event))
                .nombreEnvois(0)
                .build();
        envoyer(notification);
        repository.save(notification);
    }

    @Transactional(readOnly = true)
    public NotificationDto getById(Long id) {
        return NotificationDto.from(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> parReservation(Long reservationId) {
        return repository.findByReservationId(reservationId).stream()
                .map(NotificationDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> toutes() {
        return repository.findAll().stream().map(NotificationDto::from).toList();
    }

    // Renvoyer le billet (ex. le client n'a pas recu l'e-mail)
    @Transactional
    public NotificationDto renvoyer(Long id) {
        Notification notification = trouver(id);
        envoyer(notification);
        return NotificationDto.from(notification);
    }

    // Un echec d'envoi est enregistre (statut ECHEC) mais ne fait jamais echouer la reservation
    private void envoyer(Notification notification) {
        notification.setNombreEnvois(notification.getNombreEnvois() + 1);
        notification.setDate(LocalDateTime.now());
        try {
            envoiService.envoyer(notification.getCanal(), notification.getDestinataire(),
                    notification.getSujet(), notification.getContenu());
            notification.setStatut(StatutNotification.ENVOYEE);
            notification.setErreur(null);
        } catch (Exception e) {
            log.error("Echec d'envoi de la notification pour la reservation {} : {}",
                    notification.getReservationId(), e.getMessage());
            notification.setStatut(StatutNotification.ECHEC);
            notification.setErreur(e.getMessage());
        }
        meterRegistry.counter("ticketflow.notifications", "statut", notification.getStatut().name()).increment();
    }

    private String construireContenu(ReservationConfirmeeEvent e) {
        return """
                Bonjour,

                Votre reservation est confirmee.
                Evenement : %s
                Categorie : %s
                Nombre de billets : %d
                Montant paye : %s DT

                Code de votre billet : %s
                Presentez le QR code de ce billet a l'entree.

                Merci d'avoir choisi TicketFlow !""".formatted(
                e.evenementTitre(), e.categorieNom(), e.quantite(), e.montant(), e.codeQR());
    }

    private Notification trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Notification introuvable : id = " + id));
    }
}
