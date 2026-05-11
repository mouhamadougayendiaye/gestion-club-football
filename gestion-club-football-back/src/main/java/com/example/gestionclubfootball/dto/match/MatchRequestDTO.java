package com.example.gestionclubfootball.dto.match;

import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequestDTO {

    @NotNull(message = "La date du match est obligatoire")
    private LocalDate dateMatch;

    @NotBlank(message = "Le lieu est obligatoire")
    private String lieu;

    @NotNull(message = "Le statut est obligatoire")
    private StatutMatch statut;

    @NotNull(message = "L'entraîneur est obligatoire")
    private Long entraineurId;

    @NotNull(message = "Le type de match est obligatoire")
    private TypeMatch typeMatch;
}