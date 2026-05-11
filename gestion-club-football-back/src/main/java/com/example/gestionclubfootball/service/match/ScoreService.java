package com.example.gestionclubfootball.service.match;

import com.example.gestionclubfootball.dto.match.ScoreRequestDTO;
import com.example.gestionclubfootball.dto.match.ScoreResponseDTO;

public interface ScoreService {
    ScoreResponseDTO getScoreByMatchId(Long matchId);
    ScoreResponseDTO createScore(ScoreRequestDTO scoreRequestDTO);
    ScoreResponseDTO updateScore(Long id, ScoreRequestDTO scoreRequestDTO);
    ScoreResponseDTO getScoreById(Long id);
    void deleteScore(Long id);
}