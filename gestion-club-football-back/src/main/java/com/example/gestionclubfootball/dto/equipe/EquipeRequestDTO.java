package com.example.gestionclubfootball.dto.equipe;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import com.example.gestionclubfootball.validation.AnneeMaxCourante;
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
    @AnneeMaxCourante
    private int anneeCreation;

    @NotNull(message = "La catégorie est obligatoire")
    private Categorie categorie;
}