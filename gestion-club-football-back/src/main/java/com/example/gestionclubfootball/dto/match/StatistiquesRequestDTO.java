package com.example.gestionclubfootball.dto.match;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesRequestDTO {

    @Min(value = 0, message = "La possession ne peut pas être négative")
    @Max(value = 100, message = "La possession ne peut pas dépasser 100%")
    private double possession;

    @Min(value = 0, message = "Les tirs au but ne peuvent pas être négatifs")
    private int tirsAuBut;

    @Min(value = 0, message = "Les corners ne peuvent pas être négatifs")
    private int corners;

    @Min(value = 0, message = "Les fautes ne peuvent pas être négatives")
    private int fautes;

    @NotNull(message = "Le match est obligatoire")
    private Long matchId;
}