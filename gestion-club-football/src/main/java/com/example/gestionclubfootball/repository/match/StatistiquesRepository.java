package com.example.gestionclubfootball.repository.match;

import com.example.gestionclubfootball.entity.match.Statistiques;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatistiquesRepository extends JpaRepository<Statistiques, Long> {
    List<Statistiques> findByMatchId(Long matchId);
}
