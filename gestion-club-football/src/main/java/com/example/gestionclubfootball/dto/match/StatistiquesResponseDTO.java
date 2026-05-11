package com.example.gestionclubfootball.dto.match;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesResponseDTO {

    private Long id;
    private double possession;
    private int tirsAuBut;
    private int corners;
    private int fautes;
    private LocalDate dateMatch;
    private String lieu;
}