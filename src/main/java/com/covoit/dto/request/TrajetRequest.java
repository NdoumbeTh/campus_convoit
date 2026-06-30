package com.covoit.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrajetRequest {

    @NotBlank(message = "La ville de départ est obligatoire")
    private String villeDepart;

    @NotBlank(message = "La ville d'arrivée est obligatoire")
    private String villeArrivee;

    @Future(message = "La date de départ doit être dans le futur")
    @NotNull(message = "La date de départ est obligatoire")
    private LocalDateTime dateHeureDepart;

    @Min(value = 1, message = "Le nombre de places doit être au moins 1")
    private int placesTotal;

    @Min(value = 0, message = "Le prix ne peut pas être négatif")
    private double prixParPlace;
}
