package com.example.gestionclubfootball.dto.match;

import com.example.gestionclubfootball.enums.match.Resultat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreResponseDTO {

    private Long id;
    private int butsDomicile;
    private int butsVisiteur;
    private Resultat resultat;
}