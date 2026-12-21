package com.ticketflow.billetterie.repository;

import com.ticketflow.billetterie.entity.Reservation;
import com.ticketflow.billetterie.entity.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientIdOrderByDateCreationDesc(Long clientId);

    List<Reservation> findByStatutAndDateExpirationBefore(StatutReservation statut, LocalDateTime date);

    List<Reservation> findByStatutInAndPlacesLibereesFalse(Collection<StatutReservation> statuts);

    long countByStatut(StatutReservation statut);

    // null s'il n'y a encore aucune reservation confirmee
    @Query("select sum(r.quantite) from Reservation r " +
           "where r.statut = com.ticketflow.billetterie.entity.StatutReservation.CONFIRMEE")
    Long billetsVendus();

    @Query("select sum(r.montant) from Reservation r " +
           "where r.statut = com.ticketflow.billetterie.entity.StatutReservation.CONFIRMEE")
    BigDecimal chiffreAffaires();
}
