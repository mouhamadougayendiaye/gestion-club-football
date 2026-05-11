package com.example.gestionclubfootball.dto.entraineur;

import com.example.gestionclubfootball.enums.staff.Specialite;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntraineurResponseDTO {

    private Long id;
    private String nom;
    private String prenom;
    private LocalDate dateEmbauche;
    private Specialite specialite;
    private String equipeNom;
}