package com.example.gestionclubfootball.repository.equipe;

import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipeRepository extends JpaRepository<Equipe, Long>, JpaSpecificationExecutor<Equipe> {
    List<Equipe> findByCategorie(Categorie categorie);
}
