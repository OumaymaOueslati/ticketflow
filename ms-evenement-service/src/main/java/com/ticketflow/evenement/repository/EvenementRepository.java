package com.ticketflow.evenement.repository;

import com.ticketflow.evenement.entity.Evenement;
import com.ticketflow.evenement.entity.StatutEvenement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvenementRepository extends JpaRepository<Evenement, Long> {

    // EntityGraph : charge les categories en une seule requete (catalogue rapide)
    @EntityGraph(attributePaths = "categories")
    List<Evenement> findByStatutOrderByDateAsc(StatutEvenement statut);
}
