package com.covoit.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ReservationRequest {

    @Min(value = 1, message = "Vous devez réserver au moins 1 place")
    private int nbPlaces;
}
