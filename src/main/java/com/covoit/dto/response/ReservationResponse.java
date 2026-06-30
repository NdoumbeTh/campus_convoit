package com.covoit.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class ReservationResponse {
    private Long id;
    private Long trajetId;
    private String villeDepart;
    private String villeArrivee;
    private LocalDateTime dateHeureDepart;
    private UtilisateurResponse passager;
    private int nbPlaces;
    private String statut;
    private LocalDateTime dateReservation;
}
