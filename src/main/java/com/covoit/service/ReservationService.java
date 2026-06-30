package com.covoit.service;

import com.covoit.dto.request.ReservationRequest;
import com.covoit.dto.response.ReservationResponse;
import com.covoit.dto.response.UtilisateurResponse;
import com.covoit.entity.Reservation;
import com.covoit.entity.Trajet;
import com.covoit.entity.Utilisateur;
import com.covoit.exception.ConflictException;
import com.covoit.exception.ForbiddenException;
import com.covoit.exception.NotFoundException;
import com.covoit.repository.ReservationRepository;
import com.covoit.repository.TrajetRepository;
import com.covoit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TrajetRepository trajetRepository;
    private final UtilisateurRepository utilisateurRepository;

    // ── Réserver ────────────────────────────────────────────────────────────

    @Transactional
    public ReservationResponse reserver(Long trajetId, ReservationRequest request, String username) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        Utilisateur passager = findUtilisateurOrThrow(username);

        // Règle : on ne réserve pas son propre trajet
        if (trajet.getConducteur().getUsername().equals(username)) {
            throw new ConflictException("Vous ne pouvez pas réserver votre propre trajet");
        }

        // Règle : trajet doit être OUVERT
        if (!"OUVERT".equals(trajet.getStatut())) {
            throw new ConflictException("Ce trajet est " + trajet.getStatut().toLowerCase() + " — réservation impossible");
        }

        // Règle : trajet pas encore passé
        if (trajet.getDateHeureDepart().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Ce trajet est déjà passé");
        }

        // Règle : pas de double réservation active
        reservationRepository.findReservationConfirmee(passager.getId(), trajetId)
                .ifPresent(r -> {
                    throw new ConflictException("Vous avez déjà une réservation confirmée sur ce trajet");
                });

        // Règle : assez de places disponibles
        if (request.getNbPlaces() > trajet.getPlacesDisponibles()) {
            throw new ConflictException("Places insuffisantes : " + trajet.getPlacesDisponibles() + " disponible(s)");
        }

        // Créer la réservation
        Reservation reservation = Reservation.builder()
                .trajet(trajet)
                .passager(passager)
                .nbPlaces(request.getNbPlaces())
                .statut("CONFIRMEE")
                .dateReservation(LocalDateTime.now())
                .build();
        reservation = reservationRepository.save(reservation);

        // Décrémenter les places et mettre à jour le statut du trajet
        trajet.setPlacesDisponibles(trajet.getPlacesDisponibles() - request.getNbPlaces());
        if (trajet.getPlacesDisponibles() == 0) {
            trajet.setStatut("COMPLET");
        }
        trajetRepository.save(trajet);

        return toResponse(reservation);
    }

    // ── Mes réservations ────────────────────────────────────────────────────

    public List<ReservationResponse> mesReservations(String username) {
        Utilisateur passager = findUtilisateurOrThrow(username);
        return reservationRepository.findByPassagerId(passager.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Annuler une réservation ─────────────────────────────────────────────

    @Transactional
    public void annuler(Long reservationId, String username, boolean isAdmin) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable : " + reservationId));

        // Règle : seul le passager propriétaire ou un ADMIN peut annuler
        if (!isAdmin && !reservation.getPassager().getUsername().equals(username)) {
            throw new ForbiddenException("Vous ne pouvez annuler que vos propres réservations");
        }

        if ("ANNULEE".equals(reservation.getStatut())) {
            throw new ConflictException("Cette réservation est déjà annulée");
        }

        // Annuler et restituer les places
        reservation.setStatut("ANNULEE");
        reservationRepository.save(reservation);

        Trajet trajet = reservation.getTrajet();
        trajet.setPlacesDisponibles(trajet.getPlacesDisponibles() + reservation.getNbPlaces());

        // Si le trajet était COMPLET, il repasse OUVERT
        if ("COMPLET".equals(trajet.getStatut())) {
            trajet.setStatut("OUVERT");
        }
        trajetRepository.save(trajet);
    }

    // ── Utilitaires internes ────────────────────────────────────────────────

    private Trajet findTrajetOrThrow(Long id) {
        return trajetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Trajet introuvable : " + id));
    }

    private Utilisateur findUtilisateurOrThrow(String username) {
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + username));
    }

    public ReservationResponse toResponse(Reservation r) {
        UtilisateurResponse passagerDto = UtilisateurResponse.builder()
                .id(r.getPassager().getId())
                .username(r.getPassager().getUsername())
                .nom(r.getPassager().getNom())
                .prenom(r.getPassager().getPrenom())
                .email(r.getPassager().getEmail())
                .role(r.getPassager().getRole())
                .build();

        return ReservationResponse.builder()
                .id(r.getId())
                .trajetId(r.getTrajet().getId())
                .villeDepart(r.getTrajet().getVilleDepart())
                .villeArrivee(r.getTrajet().getVilleArrivee())
                .dateHeureDepart(r.getTrajet().getDateHeureDepart())
                .passager(passagerDto)
                .nbPlaces(r.getNbPlaces())
                .statut(r.getStatut())
                .dateReservation(r.getDateReservation())
                .build();
    }
}
