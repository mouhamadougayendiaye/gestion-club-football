package com.example.gestionclubfootball.service.match;

import com.example.gestionclubfootball.dto.match.StatistiquesRequestDTO;
import com.example.gestionclubfootball.dto.match.StatistiquesResponseDTO;

import java.util.List;

public interface StatistiquesService {
    List<StatistiquesResponseDTO> getStatistiquesByMatchId(Long matchId);
    StatistiquesResponseDTO getStatistiquesById(Long id);
    StatistiquesResponseDTO createStatistiques(StatistiquesRequestDTO statistiquesRequestDTO);
    StatistiquesResponseDTO updateStatistiques(Long id, StatistiquesRequestDTO statistiquesRequestDTO);
    void deleteStatistiques(Long id);
}