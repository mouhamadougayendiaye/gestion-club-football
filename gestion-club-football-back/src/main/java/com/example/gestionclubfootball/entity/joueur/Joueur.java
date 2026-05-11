package com.example.gestionclubfootball.entity.joueur;

import com.example.gestionclubfootball.entity.entraineur.Entraineur;
import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.entity.staff.Medecin;
import com.example.gestionclubfootball.entity.transfert.Transfert;
import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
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
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "uk_joueur_numero_equipe",
                columnNames = {"numero", "equipe_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Joueur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private String nationalite;
    private int age;
    private String numero;

    @Enumerated(EnumType.STRING)
    private Poste poste;

    @Enumerated(EnumType.STRING)
    private Situation situation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @OneToMany(mappedBy = "joueur", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Transfert> transferts = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "joueur_match",
            joinColumns = @JoinColumn(name = "joueur_id"),
            inverseJoinColumns = @JoinColumn(name = "match_id")
    )
    private Set<Match> matchs = new HashSet<>();
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "joueur_entraineur",
            joinColumns = @JoinColumn(name = "joueur_id"),
            inverseJoinColumns = @JoinColumn(name = "entraineur_id")
    )
    private Set<Entraineur> entraineurs = new HashSet<>();

    @ManyToMany(mappedBy = "joueurs", fetch = FetchType.LAZY)
    private Set<Medecin> medecins = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Joueur)) return false;
        Joueur joueur = (Joueur) o;
        return id != null && id.equals(joueur.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
