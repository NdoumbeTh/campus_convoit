package com.covoit.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data @Builder
public class TrajetResponse {
    private Long id;
    private String villeDepart;
    private String villeArrivee;
    private LocalDateTime dateHeureDepart;
    private int placesTotal;
    private int placesDisponibles;
    private double prixParPlace;
    private String statut;
    private UtilisateurResponse conducteur; // conducteur sans password
}
