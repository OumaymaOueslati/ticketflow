package com.ticketflow.notification.repository;

import com.ticketflow.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByReservationId(Long reservationId);

    List<Notification> findByReservationId(Long reservationId);
}
