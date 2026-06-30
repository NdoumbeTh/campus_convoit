package com.covoit.repository;

import com.covoit.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // Query method dérivée : recherche par username
    Optional<Utilisateur> findByUsername(String username);

    // Query method dérivée : vérifie si un username existe
    boolean existsByUsername(String username);

    // Query method dérivée : vérifie si un email existe
    boolean existsByEmail(String email);
}
