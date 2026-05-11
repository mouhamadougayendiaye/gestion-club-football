package com.example.gestionclubfootball.entity.match;

import com.example.gestionclubfootball.enums.match.Resultat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int butsDomicile;
    private int butsVisiteur;

    @Enumerated(EnumType.STRING)
    private Resultat resultat;

    @OneToOne(mappedBy = "score", fetch = FetchType.LAZY)
    private Match match;
}
