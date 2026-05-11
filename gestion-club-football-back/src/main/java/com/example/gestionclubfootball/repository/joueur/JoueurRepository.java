package com.example.gestionclubfootball.repository.joueur;

import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JoueurRepository extends JpaRepository<Joueur, Long>, JpaSpecificationExecutor<Joueur> {
    List<Joueur> findByPoste(Poste poste);
    List<Joueur> findBySituation(Situation situation);
    List<Joueur> findByEquipeId(Long equipeId);

    // Pour la contrainte d'unicite : numero unique au sein d'une equipe.
    boolean existsByNumeroAndEquipeId(String numero, Long equipeId);
    // Variante "sauf moi" : utile en update pour ne pas se bloquer sur le joueur en cours d'edition.
    boolean existsByNumeroAndEquipeIdAndIdNot(String numero, Long equipeId, Long id);
}
