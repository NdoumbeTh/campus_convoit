package com.covoit.controller;

import com.covoit.dto.request.TrajetRequest;
import com.covoit.dto.response.ReservationResponse;
import com.covoit.dto.response.TrajetResponse;
import com.covoit.entity.Reservation;
import com.covoit.service.ReservationService;
import com.covoit.service.TrajetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/trajets")
@RequiredArgsConstructor
@Tag(name = "Trajets", description = "Gestion des trajets de covoiturage")
public class TrajetController {

    private final TrajetService trajetService;
    private final ReservationService reservationService;

    // GET /api/trajets?depart=&arrivee=&date=  — PUBLIC
    @GetMapping
    @Operation(summary = "Rechercher des trajets (public)")
    public ResponseEntity<List<TrajetResponse>> search(
            @RequestParam(required = false) String depart,
            @RequestParam(required = false) String arrivee,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return ResponseEntity.ok(trajetService.searchTrajets(depart, arrivee, date));
    }

    // GET /api/trajets/{id}  — PUBLIC
    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un trajet (public)")
    public ResponseEntity<TrajetResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.getById(id));
    }

    // POST /api/trajets  — Connecté
    @PostMapping
    @Operation(summary = "Proposer un trajet", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<TrajetResponse> create(
            @Valid @RequestBody TrajetRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trajetService.create(request, userDetails.getUsername()));
    }

    // PUT /api/trajets/{id}  — Conducteur uniquement
    @PutMapping("/{id}")
    @Operation(summary = "Modifier son trajet", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<TrajetResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TrajetRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(trajetService.update(id, request, userDetails.getUsername()));
    }

    // DELETE /api/trajets/{id}  — Conducteur ou ADMIN
    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler un trajet", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        trajetService.delete(id, userDetails.getUsername(), isAdmin);
        return ResponseEntity.noContent().build();
    }

    // GET /api/trajets/{id}/reservations  — Conducteur uniquement
    @GetMapping("/{id}/reservations")
    @Operation(summary = "Voir les passagers de son trajet", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ReservationResponse>> getPassagers(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        // On délègue la vérification ownership au service
        trajetService.findTrajetOrThrow(id); // 404 si inexistant
        List<Reservation> reservations = (List<Reservation>) trajetService.getPassagers(id, userDetails.getUsername());
        List<ReservationResponse> response = reservations.stream()
                .map(reservationService::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }
}
