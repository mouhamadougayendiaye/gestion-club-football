package com.example.gestionclubfootball.dto.match;

import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponseDTO {

    private Long id;
    private LocalDate dateMatch;
    private String lieu;
    private StatutMatch statut;
    private TypeMatch typeMatch;
    private Long entraineurId;
    private String entraineurNom;
    private String entraineurPrenom;
    private ScoreResponseDTO score;
}