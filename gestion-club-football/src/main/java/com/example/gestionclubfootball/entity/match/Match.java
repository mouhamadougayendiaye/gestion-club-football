package com.example.gestionclubfootball.entity.match;


import com.example.gestionclubfootball.entity.entraineur.Entraineur;
import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "matchs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate dateMatch;
    private String lieu;

    @Enumerated(EnumType.STRING)
    private StatutMatch statut;

    @Enumerated(EnumType.STRING)
    private TypeMatch typeMatch;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "score_id")
    private Score score;

    @ManyToMany(mappedBy = "matchs", fetch = FetchType.LAZY)
    private Set<Joueur> joueurs = new HashSet<>();

    @OneToMany(mappedBy = "match", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Statistiques> statistiques = new ArrayList<>();

    @ManyToMany(mappedBy = "matches", fetch = FetchType.LAZY)
    private Set<Equipe> equipes = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entraineur_id")
    private Entraineur entraineur;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Match)) return false;
        Match match = (Match) o;
        return id != null && id.equals(match.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
