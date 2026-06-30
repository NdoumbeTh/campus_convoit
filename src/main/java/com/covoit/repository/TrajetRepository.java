package com.covoit.repository;

import com.covoit.entity.Trajet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TrajetRepository extends JpaRepository<Trajet, Long> {

    // Query method dérivée : trajets d'un conducteur
    List<Trajet> findByConducteurId(Long conducteurId);

    // Query method dérivée : trajets OUVERTS par ville de départ
    List<Trajet> findByVilleDepartAndStatut(String villeDepart, String statut);

    // Requête @Query (JPQL) : recherche flexible avec filtres optionnels
    @Query("""
        SELECT t FROM Trajet t
        WHERE (:depart IS NULL OR LOWER(t.villeDepart) LIKE LOWER(CONCAT('%', :depart, '%')))
          AND (:arrivee IS NULL OR LOWER(t.villeArrivee) LIKE LOWER(CONCAT('%', :arrivee, '%')))
          AND (:date IS NULL OR CAST(t.dateHeureDepart AS date) = CAST(:date AS date))
          AND t.statut != 'ANNULE'
        ORDER BY t.dateHeureDepart ASC
        """)
    List<Trajet> searchTrajets(
            @Param("depart") String depart,
            @Param("arrivee") String arrivee,
            @Param("date") LocalDateTime date
    );
}
