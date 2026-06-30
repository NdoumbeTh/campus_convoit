package com.covoit.repository;

import com.covoit.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Query method dérivée : réservations d'un passager
    List<Reservation> findByPassagerId(Long passagerId);

    // Query method dérivée : réservations d'un trajet
    List<Reservation> findByTrajetId(Long trajetId);

    // Requête @Query : vérifie si un passager a déjà une réservation CONFIRMEE sur un trajet
    @Query("""
        SELECT r FROM Reservation r
        WHERE r.passager.id = :passagerId
          AND r.trajet.id = :trajetId
          AND r.statut = 'CONFIRMEE'
        """)
    Optional<Reservation> findReservationConfirmee(
            @Param("passagerId") Long passagerId,
            @Param("trajetId") Long trajetId
    );

    // Toutes les réservations CONFIRMEES d'un trajet (pour annulation en cascade)
    List<Reservation> findByTrajetIdAndStatut(Long trajetId, String statut);
}
