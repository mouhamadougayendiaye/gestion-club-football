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
}
