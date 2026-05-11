package com.example.gestionclubfootball.dto.transfert;

import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransfertRequestDTO {

    @NotNull(message = "La date de transfert est obligatoire")
    private LocalDate dateTransfert;

    @Min(value = 0, message = "Le montant ne peut pas être négatif")
    private double montant;

    @NotBlank(message = "Le club de destination est obligatoire")
    private String clubDestination;

    @Min(value = 0, message = "La durée ne peut pas être négative")
    private int duree;

    @NotNull(message = "Le type de transfert est obligatoire")
    private TypeTransfert type;

    @NotNull(message = "Le joueur est obligatoire")
    private Long joueurId;
}