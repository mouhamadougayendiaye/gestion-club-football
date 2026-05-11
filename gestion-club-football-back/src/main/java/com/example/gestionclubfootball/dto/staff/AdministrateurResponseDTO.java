package com.example.gestionclubfootball.dto.staff;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdministrateurResponseDTO {

    private Long id;
    private String nom;
    private String prenom;
    private String role;
    private String email;
    private String equipeNom;
}