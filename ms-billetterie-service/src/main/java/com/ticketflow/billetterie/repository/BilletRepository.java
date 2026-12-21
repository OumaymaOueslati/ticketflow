package com.ticketflow.billetterie.repository;

import com.ticketflow.billetterie.entity.Billet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BilletRepository extends JpaRepository<Billet, Long> {

    Optional<Billet> findByReservationId(Long reservationId);
}
