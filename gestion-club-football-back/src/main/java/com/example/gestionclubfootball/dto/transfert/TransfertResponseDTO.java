package com.example.gestionclubfootball.dto.transfert;

import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransfertResponseDTO {

    private Long id;
    private LocalDate dateTransfert;
    private double montant;
    private String clubDestination;
    private int duree;
    private TypeTransfert type;
    private Long joueurId;
    private String joueurNom;
    private String joueurPrenom;
}