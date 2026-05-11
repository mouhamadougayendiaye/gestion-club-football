package com.example.gestionclubfootball.dto.joueur;

import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JoueurResponseDTO {

    private Long id;
    private String nom;
    private String prenom;
    private String nationalite;
    private int age;
    private String numero;
    private Poste poste;
    private Situation situation;
    private Long equipeId;
    private String equipeNom;
}