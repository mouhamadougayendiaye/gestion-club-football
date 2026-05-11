package com.example.gestionclubfootball.dto.joueur;


import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JoueurRequestDTO {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "La nationalité est obligatoire")
    private String nationalite;

    @Min(value = 15, message = "L'âge minimum est 15 ans")
    @Max(value = 45, message = "L'âge maximum est 45 ans")
    private int age;

    @NotBlank(message = "Le numéro est obligatoire")
    private String numero;

    @NotNull(message = "Le poste est obligatoire")
    private Poste poste;

    @NotNull(message = "La situation est obligatoire")
    private Situation situation;

    @NotNull(message = "L'équipe est obligatoire")
    private Long equipeId;

}