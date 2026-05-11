package com.example.gestionclubfootball.service.match;

import com.example.gestionclubfootball.dto.match.ScoreRequestDTO;
import com.example.gestionclubfootball.dto.match.ScoreResponseDTO;
import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.entity.match.Score;
import com.example.gestionclubfootball.enums.match.Resultat;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ConflictException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.match.ScoreMapper;
import com.example.gestionclubfootball.repository.match.MatchRepository;
import com.example.gestionclubfootball.repository.match.ScoreRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final ScoreRepository scoreRepository;
    private final MatchRepository matchRepository;
    private final ScoreMapper scoreMapper;

    @Override
    public ScoreResponseDTO getScoreById(Long id) {
        log.info("Récupération du score avec l'id {}", id);
        Score score = scoreRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Score avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Score avec l'id " + id + " introuvable");
                });
        return scoreMapper.toResponseDTO(score);
    }

    @Override
    public ScoreResponseDTO getScoreByMatchId(Long matchId) {
        log.info("Récupération du score du match avec l'id {}", matchId);
        Score score = scoreRepository.findByMatchId(matchId)
                .orElseThrow(() -> {
                    log.error("Score du match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Score du match avec l'id " + matchId + " introuvable");
                });
        return scoreMapper.toResponseDTO(score);
    }


    @Override
    public ScoreResponseDTO createScore(ScoreRequestDTO scoreRequestDTO) {
        log.info("Création d'un score pour le match avec l'id {}", scoreRequestDTO.getMatchId());
        Match match = matchRepository.findById(scoreRequestDTO.getMatchId())
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", scoreRequestDTO.getMatchId());
                    return new ResourceNotFoundException("Match avec l'id " + scoreRequestDTO.getMatchId() + " introuvable");
                });
        // Protection : un match a au plus UN score (OneToOne). Si deja un, on refuse.
        if (match.getScore() != null) {
            throw new ConflictException("Ce match a deja un score. Utilisez l'endpoint de mise a jour.");
        }
        Score score = scoreMapper.toEntity(scoreRequestDTO);
        score.setMatch(match);
        // Calcul automatique du résultat
        if (score.getButsDomicile() > score.getButsVisiteur()) {
            score.setResultat(Resultat.VICTOIRE);
        } else if (score.getButsDomicile() < score.getButsVisiteur()) {
            score.setResultat(Resultat.DEFAITE);
        } else {
            score.setResultat(Resultat.NUL);
        }
        Score saved = scoreRepository.save(score);

        // BUG FIX : Match est le cote owning de la OneToOne (@JoinColumn(name="score_id")).
        // Sans cette ligne, la colonne matchs.score_id reste NULL et le score ne remonte
        // pas dans MatchResponseDTO -> "Saisir score" reste affiche.
        match.setScore(saved);
        matchRepository.save(match);

        log.info("Score créé avec succès pour le match {}", scoreRequestDTO.getMatchId());
        return scoreMapper.toResponseDTO(saved);
    }

    @Override
    public ScoreResponseDTO updateScore(Long id, ScoreRequestDTO scoreRequestDTO) {
        log.info("Mise à jour du score avec l'id {}", id);
        Score score = scoreRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Score avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Score avec l'id " + id + " introuvable");
                });
        score.setButsDomicile(scoreRequestDTO.getButsDomicile());
        score.setButsVisiteur(scoreRequestDTO.getButsVisiteur());
        // Recalcul automatique du résultat
        if (score.getButsDomicile() > score.getButsVisiteur()) {
            score.setResultat(Resultat.VICTOIRE);
        } else if (score.getButsDomicile() < score.getButsVisiteur()) {
            score.setResultat(Resultat.DEFAITE);
        } else {
            score.setResultat(Resultat.NUL);
        }
        try {
            Score updated = scoreRepository.save(score);
            log.info("Score mis à jour avec succès : {}", updated.getId());
            return scoreMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du score : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour du score");
        }
    }

    @Override
    public void deleteScore(Long id) {
        log.info("Suppression du score avec l'id {}", id);
        Score score = scoreRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Score avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Score avec l'id " + id + " introuvable");
                });
        // BUG FIX : Avant de supprimer le Score, on doit retirer la reference cote Match
        // (sinon violation de contrainte FK : matchs.score_id pointe encore vers ce score).
        Match match = score.getMatch();
        if (match != null) {
            match.setScore(null);
            matchRepository.save(match);
        }
        scoreRepository.delete(score);
        log.info("Score avec l'id {} supprimé avec succès", id);
    }
}