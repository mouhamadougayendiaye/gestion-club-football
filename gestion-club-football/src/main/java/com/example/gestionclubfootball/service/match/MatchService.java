package com.example.gestionclubfootball.service.match;

import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.match.MatchRequestDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface MatchService {

    List<MatchResponseDTO> getAllMatchs();
    MatchResponseDTO getMatchById(Long id);
    MatchResponseDTO createMatch(MatchRequestDTO matchRequestDTO);
    MatchResponseDTO updateMatch(Long id, MatchRequestDTO matchRequestDTO);
    void deleteMatch(Long id);
    List<MatchResponseDTO> getMatchsByStatut(StatutMatch statut);
    List<MatchResponseDTO> getMatchsByTypeMatch(TypeMatch typeMatch);
    List<MatchResponseDTO> getMatchsByLieu(String lieu);
    List<MatchResponseDTO> getMatchsByDate(LocalDate dateMatch);
    List<MatchResponseDTO> getMatchsAVenir();
    List<MatchResponseDTO> getMatchsPasses();
    MatchResponseDTO updateStatutMatch(Long id, StatutMatch statut);
    MatchResponseDTO ajouterJoueur(Long matchId, Long joueurId);
    MatchResponseDTO retirerJoueur(Long matchId, Long joueurId);
    MatchResponseDTO ajouterEquipe(Long matchId, Long equipeId);
    MatchResponseDTO retirerEquipe(Long matchId, Long equipeId);
    List<JoueurResponseDTO> getJoueursByMatch(Long matchId);
    List<EquipeResponseDTO> getEquipesByMatch(Long matchId);
    Page<MatchResponseDTO> searchMatchs(
            String lieu,
            StatutMatch statut,
            TypeMatch typeMatch,
            LocalDate dateDebut,
            LocalDate dateFin,
            int page,
            int size,
            String sortBy,
            String sortDir);
}