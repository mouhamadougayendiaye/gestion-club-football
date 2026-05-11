package com.example.gestionclubfootball.service.match;

import com.example.gestionclubfootball.dto.match.StatistiquesRequestDTO;
import com.example.gestionclubfootball.dto.match.StatistiquesResponseDTO;
import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.entity.match.Statistiques;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.match.StatistiquesMapper;
import com.example.gestionclubfootball.repository.match.MatchRepository;
import com.example.gestionclubfootball.repository.match.StatistiquesRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class StatistiquesServiceImpl implements StatistiquesService {

    private final StatistiquesRepository statistiquesRepository;
    private final MatchRepository matchRepository;
    private final StatistiquesMapper statistiquesMapper;

    @Override
    public StatistiquesResponseDTO getStatistiquesById(Long id) {
        log.info("Récupération des statistiques avec l'id {}", id);
        Statistiques statistiques = statistiquesRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Statistiques avec l'id {} introuvables", id);
                    return new ResourceNotFoundException("Statistiques avec l'id " + id + " introuvables");
                });
        return statistiquesMapper.toResponseDTO(statistiques);
    }

    @Override
    public List<StatistiquesResponseDTO> getStatistiquesByMatchId(Long matchId) {
        log.info("Récupération des statistiques du match avec l'id {}", matchId);
        List<StatistiquesResponseDTO> statistiques = statistiquesRepository.findByMatchId(matchId)
                .stream()
                .map(statistiquesMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (statistiques.isEmpty()) {
            log.error("Aucune statistique trouvée pour le match avec l'id {}", matchId);
        }
        return statistiques;
    }

    @Override
    public StatistiquesResponseDTO createStatistiques(StatistiquesRequestDTO statistiquesRequestDTO) {
        log.info("Création des statistiques pour le match avec l'id {}", statistiquesRequestDTO.getMatchId());
        Match match = matchRepository.findById(statistiquesRequestDTO.getMatchId())
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", statistiquesRequestDTO.getMatchId());
                    return new ResourceNotFoundException("Match avec l'id " + statistiquesRequestDTO.getMatchId() + " introuvable");
                });
        try {
            Statistiques statistiques = statistiquesMapper.toEntity(statistiquesRequestDTO);
            statistiques.setMatch(match);
            Statistiques saved = statistiquesRepository.save(statistiques);
            log.info("Statistiques créées avec succès pour le match {}", statistiquesRequestDTO.getMatchId());
            return statistiquesMapper.toResponseDTO(saved);
        } catch (Exception e) {
            log.error("Erreur lors de la création des statistiques : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la création des statistiques");
        }
    }

    @Override
    public StatistiquesResponseDTO updateStatistiques(Long id, StatistiquesRequestDTO statistiquesRequestDTO) {
        log.info("Mise à jour des statistiques avec l'id {}", id);
        Statistiques statistiques = statistiquesRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Statistiques avec l'id {} introuvables", id);
                    return new ResourceNotFoundException("Statistiques avec l'id " + id + " introuvables");
                });
        statistiques.setPossession(statistiquesRequestDTO.getPossession());
        statistiques.setTirsAuBut(statistiquesRequestDTO.getTirsAuBut());
        statistiques.setCorners(statistiquesRequestDTO.getCorners());
        statistiques.setFautes(statistiquesRequestDTO.getFautes());
        try {
            Statistiques updated = statistiquesRepository.save(statistiques);
            log.info("Statistiques mises à jour avec succès : {}", updated.getId());
            return statistiquesMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour des statistiques : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour des statistiques");
        }
    }

    @Override
    public void deleteStatistiques(Long id) {
        log.info("Suppression des statistiques avec l'id {}", id);
        Statistiques statistiques = statistiquesRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Statistiques avec l'id {} introuvables", id);
                    return new ResourceNotFoundException("Statistiques avec l'id " + id + " introuvables");
                });
        try {
            statistiquesRepository.delete(statistiques);
            log.info("Statistiques avec l'id {} supprimées avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression des statistiques : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression des statistiques");
        }
    }
}