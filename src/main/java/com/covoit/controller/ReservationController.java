package com.covoit.controller;

import com.covoit.dto.request.ReservationRequest;
import com.covoit.dto.response.ReservationResponse;
import com.covoit.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "Réserver, consulter et annuler des places")
public class ReservationController {

    private final ReservationService reservationService;

    // POST /api/trajets/{id}/reservations  — Connecté
    @PostMapping("/api/trajets/{id}/reservations")
    @Operation(summary = "Réserver des places sur un trajet", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReservationResponse> reserver(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserver(id, request, userDetails.getUsername()));
    }

    // GET /api/mes-reservations  — Connecté
    @GetMapping("/api/mes-reservations")
    @Operation(summary = "Voir mes réservations", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ReservationResponse>> mesReservations(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reservationService.mesReservations(userDetails.getUsername()));
    }

    // DELETE /api/reservations/{id}  — Passager propriétaire ou ADMIN
    @DeleteMapping("/api/reservations/{id}")
    @Operation(summary = "Annuler une réservation", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> annuler(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        reservationService.annuler(id, userDetails.getUsername(), isAdmin);
        return ResponseEntity.noContent().build();
    }
}
