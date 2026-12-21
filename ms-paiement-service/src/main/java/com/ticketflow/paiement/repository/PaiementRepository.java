package com.ticketflow.paiement.repository;

import com.ticketflow.paiement.entity.Paiement;
import com.ticketflow.paiement.entity.StatutPaiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    Optional<Paiement> findFirstByReservationIdAndStatut(Long reservationId, StatutPaiement statut);

    List<Paiement> findByReservationIdOrderByDateDesc(Long reservationId);
}
