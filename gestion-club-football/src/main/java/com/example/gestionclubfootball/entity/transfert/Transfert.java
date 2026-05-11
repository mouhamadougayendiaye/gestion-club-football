package com.example.gestionclubfootball.entity.transfert;

import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transfert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate dateTransfert;
    private double montant;
    private  String clubDestination;
    private int duree;

    @Enumerated(EnumType.STRING)
    private TypeTransfert type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "joueur_id")
    private Joueur joueur;
}
