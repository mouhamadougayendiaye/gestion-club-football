package com.example.gestionclubfootball.entity.equipe;

import com.example.gestionclubfootball.entity.entraineur.Entraineur;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.entity.staff.Administrateur;
import com.example.gestionclubfootball.entity.staff.Medecin;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private int anneeCreation;

    @Enumerated(EnumType.STRING)
    private Categorie categorie;

    @OneToMany(mappedBy = "equipe", fetch = FetchType.LAZY)
    private List<Joueur> joueurs = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "equipe_match",
            joinColumns = @JoinColumn(name = "equipe_id"),
            inverseJoinColumns = @JoinColumn(name = "match_id")
    )
    private Set<Match> matches = new HashSet<>();

    @OneToMany(mappedBy = "equipe", fetch = FetchType.LAZY)
    private List<Entraineur> entraineurs = new ArrayList<>();

    @OneToMany(mappedBy = "equipe", fetch = FetchType.LAZY)
    private List<Medecin> medecins = new ArrayList<>();

    @OneToMany(mappedBy = "equipe", fetch = FetchType.LAZY)
    private List<Administrateur> administrateurs = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Equipe)) return false;
        Equipe equipe = (Equipe) o;
        return id != null && id.equals(equipe.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
