package com.example.gestionclubfootball.entity.staff;

import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Medecin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private String specialite;
    private int numeroOrdre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "medecin_joueur",
            joinColumns = @JoinColumn(name = "medecin_id"),
            inverseJoinColumns = @JoinColumn(name = "joueur_id")
    )
    private Set<Joueur> joueurs = new HashSet<>();


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Medecin)) return false;
        Medecin medecin = (Medecin) o;
        return id != null && id.equals(medecin.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
