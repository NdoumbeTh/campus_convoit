package com.covoit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "trajets")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String villeDepart;

    @NotBlank
    private String villeArrivee;

    @Future
    @NotNull
    private LocalDateTime dateHeureDepart;

    @Min(1)
    private int placesTotal;

    @Min(0)
    private int placesDisponibles; // calculé automatiquement

    @Min(0)
    private double prixParPlace;

    @Column(nullable = false)
    private String statut; // OUVERT, COMPLET, ANNULE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conducteur_id", nullable = false)
    private Utilisateur conducteur;

    @OneToMany(mappedBy = "trajet", cascade = CascadeType.ALL)
    private List<Reservation> reservations;
}
