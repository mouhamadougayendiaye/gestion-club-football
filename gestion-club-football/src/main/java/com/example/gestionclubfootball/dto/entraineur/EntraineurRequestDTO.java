package com.example.gestionclubfootball.dto.entraineur;
import com.example.gestionclubfootball.enums.staff.Specialite;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class EntraineurRequestDTO {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotNull(message = "La date d'embauche est obligatoire")
    private LocalDate dateEmbauche;

    @NotNull(message = "La spécialité est obligatoire")
    private Specialite specialite;

    @NotNull(message = "L'équipe est obligatoire")
    private Long equipeId;
}