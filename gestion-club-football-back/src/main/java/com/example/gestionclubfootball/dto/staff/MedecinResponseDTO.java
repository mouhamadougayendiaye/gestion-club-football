package com.example.gestionclubfootball.dto.staff;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedecinResponseDTO {

    private Long id;
    private String nom;
    private String prenom;
    private String specialite;
    private int numeroOrdre;
    private String equipeNom;
}