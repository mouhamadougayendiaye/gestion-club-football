package com.example.gestionclubfootball.dto.match;

import com.example.gestionclubfootball.enums.match.Resultat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreRequestDTO {

    @Min(value = 0, message = "Les buts ne peuvent pas être négatifs")
    private int butsDomicile;

    @Min(value = 0, message = "Les buts ne peuvent pas être négatifs")
    private int butsVisiteur;

    @NotNull(message = "Le match est obligatoire")
    private Long matchId;
}