package com.example.gestionclubfootball.dto.equipe;

import com.example.gestionclubfootball.enums.equipe.Categorie;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipeResponseDTO {

    private Long id;
    private String nom;
    private int anneeCreation;
    private Categorie categorie;
}