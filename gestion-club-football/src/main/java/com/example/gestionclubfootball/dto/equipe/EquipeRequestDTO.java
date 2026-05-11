package com.example.gestionclubfootball.dto.equipe;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class EquipeRequestDTO {
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Min(value = 1900, message = "L'année de création est invalide")
    @Max(value = 2026, message = "L'année de création ne peut pas dépasser l'année en cours ")
    private int anneeCreation;

    @NotNull(message = "La catégorie est obligatoire")
    private Categorie categorie;
}