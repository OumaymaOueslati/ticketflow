package com.ticketflow.evenement.repository;

import com.ticketflow.evenement.entity.CategoriePlaces;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriePlacesRepository extends JpaRepository<CategoriePlaces, Long> {

    Optional<CategoriePlaces> findByIdAndEvenementId(Long id, Long evenementId);

    /**
     * Decrement ATOMIQUE : une seule requete UPDATE qui verifie et decremente.
     * Si deux clients reservent en meme temps les dernieres places,
     * un seul UPDATE reussit (l'autre renvoie 0) : aucune survente.
     */
    @Modifying(clearAutomatically = true)
    @Query("update CategoriePlaces c set c.placesRestantes = c.placesRestantes - :quantite " +
           "where c.id = :id and c.placesRestantes >= :quantite")
    int reserver(@Param("id") Long id, @Param("quantite") int quantite);

    /** Liberation des places, sans jamais depasser la capacite. */
    @Modifying(clearAutomatically = true)
    @Query("update CategoriePlaces c set c.placesRestantes = c.placesRestantes + :quantite " +
           "where c.id = :id and c.placesRestantes + :quantite <= c.capacite")
    int liberer(@Param("id") Long id, @Param("quantite") int quantite);
}
