package com.example.gestionclubfootball.repository.match;

import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long>, JpaSpecificationExecutor<Match> {
    List<Match> findByStatut(StatutMatch statut);
    List<Match> findByTypeMatch(TypeMatch typeMatch);
    List<Match> findByLieu(String lieu);
    List<Match> findByDateMatch(LocalDate dateMatch);
    List<Match> findByDateMatchAfterAndStatutNot(LocalDate dateMatch, StatutMatch statut);
    List<Match> findByDateMatchBefore(LocalDate dateMatch);
}
