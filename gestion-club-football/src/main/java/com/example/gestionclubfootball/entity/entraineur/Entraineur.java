package com.example.gestionclubfootball.entity.entraineur;

import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.enums.staff.Specialite;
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
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Entraineur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private LocalDate dateEmbauche;

    @Enumerated(EnumType.STRING)
    private Specialite specialite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @ManyToMany(mappedBy = "entraineurs", fetch = FetchType.LAZY)
    private Set<Joueur> joueurs = new HashSet<>();

    @OneToMany(mappedBy = "entraineur", fetch = FetchType.LAZY)
    private List<Match> matches = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entraineur)) return false;
        Entraineur entraineur = (Entraineur) o;
        return id != null && id.equals(entraineur.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
