package com.covoit.service;

import com.covoit.dto.request.TrajetRequest;
import com.covoit.dto.response.TrajetResponse;
import com.covoit.dto.response.UtilisateurResponse;
import com.covoit.entity.Reservation;
import com.covoit.entity.Trajet;
import com.covoit.entity.Utilisateur;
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
public class TrajetService {

    private final TrajetRepository trajetRepository;
    private final ReservationRepository reservationRepository;
    private final UtilisateurRepository utilisateurRepository;

    // ── Recherche publique ──────────────────────────────────────────────────

    public List<TrajetResponse> searchTrajets(String depart, String arrivee, LocalDateTime date) {
        return trajetRepository.searchTrajets(depart, arrivee, date)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TrajetResponse getById(Long id) {
        return toResponse(findTrajetOrThrow(id));
    }

    // ── Création ────────────────────────────────────────────────────────────

    @Transactional
    public TrajetResponse create(TrajetRequest request, String username) {
        Utilisateur conducteur = findUtilisateurOrThrow(username);

        Trajet trajet = Trajet.builder()
                .villeDepart(request.getVilleDepart())
                .villeArrivee(request.getVilleArrivee())
                .dateHeureDepart(request.getDateHeureDepart())
                .placesTotal(request.getPlacesTotal())
                .placesDisponibles(request.getPlacesTotal()) // au départ = total
                .prixParPlace(request.getPrixParPlace())
                .statut("OUVERT")
                .conducteur(conducteur)
                .build();

        return toResponse(trajetRepository.save(trajet));
    }

    // ── Modification ────────────────────────────────────────────────────────

    @Transactional
    public TrajetResponse update(Long id, TrajetRequest request, String username) {
        Trajet trajet = findTrajetOrThrow(id);
        checkOwnership(trajet, username); // 403 si pas propriétaire

        trajet.setVilleDepart(request.getVilleDepart());
        trajet.setVilleArrivee(request.getVilleArrivee());
        trajet.setDateHeureDepart(request.getDateHeureDepart());
        trajet.setPrixParPlace(request.getPrixParPlace());
        // Note : on ne change pas placesTotal en cours de route pour cohérence

        return toResponse(trajetRepository.save(trajet));
    }

    // ── Annulation (DELETE) ─────────────────────────────────────────────────

    @Transactional
    public void delete(Long id, String username, boolean isAdmin) {
        Trajet trajet = findTrajetOrThrow(id);

        if (!isAdmin) {
            checkOwnership(trajet, username); // 403 si pas propriétaire
        }

        // Annuler toutes les réservations CONFIRMEES en cascade
        List<Reservation> reservations = reservationRepository
                .findByTrajetIdAndStatut(id, "CONFIRMEE");
        reservations.forEach(r -> r.setStatut("ANNULEE"));
        reservationRepository.saveAll(reservations);

        trajet.setStatut("ANNULE");
        trajetRepository.save(trajet);
    }

    // ── Passagers d'un trajet (conducteur uniquement) ───────────────────────

    public List<?> getPassagers(Long trajetId, String username) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        checkOwnership(trajet, username);
        return reservationRepository.findByTrajetId(trajetId);
    }

    // ── Utilitaires internes ────────────────────────────────────────────────

    public Trajet findTrajetOrThrow(Long id) {
        return trajetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Trajet introuvable : " + id));
    }

    private Utilisateur findUtilisateurOrThrow(String username) {
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable : " + username));
    }

    private void checkOwnership(Trajet trajet, String username) {
        if (!trajet.getConducteur().getUsername().equals(username)) {
            throw new ForbiddenException("Vous n'êtes pas le conducteur de ce trajet");
        }
    }

    public TrajetResponse toResponse(Trajet t) {
        UtilisateurResponse conducteurDto = UtilisateurResponse.builder()
                .id(t.getConducteur().getId())
                .username(t.getConducteur().getUsername())
                .nom(t.getConducteur().getNom())
                .prenom(t.getConducteur().getPrenom())
                .email(t.getConducteur().getEmail())
                .role(t.getConducteur().getRole())
                .build();

        return TrajetResponse.builder()
                .id(t.getId())
                .villeDepart(t.getVilleDepart())
                .villeArrivee(t.getVilleArrivee())
                .dateHeureDepart(t.getDateHeureDepart())
                .placesTotal(t.getPlacesTotal())
                .placesDisponibles(t.getPlacesDisponibles())
                .prixParPlace(t.getPrixParPlace())
                .statut(t.getStatut())
                .conducteur(conducteurDto)
                .build();
    }
}
