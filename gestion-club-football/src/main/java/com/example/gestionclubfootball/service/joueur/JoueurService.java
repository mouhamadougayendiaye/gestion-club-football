package com.example.gestionclubfootball.service.joueur;

import com.example.gestionclubfootball.dto.joueur.JoueurRequestDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import org.springframework.data.domain.Page;

import java.util.List;

public interface JoueurService {

    Page<JoueurResponseDTO> getAllJoueurs(int page, int size, String sortBy, String sortDir);
    JoueurResponseDTO getJoueurById(Long id);
    JoueurResponseDTO createJoueur(JoueurRequestDTO joueurRequestDTO);
    JoueurResponseDTO updateJoueur(Long id, JoueurRequestDTO joueurRequestDTO);
    void deleteJoueur(Long id);
    List<JoueurResponseDTO> getJoueursByPoste(Poste poste);
    List<JoueurResponseDTO> getJoueursBySituation(Situation situation);
    List<JoueurResponseDTO> getJoueursByEquipe(Long equipeId);
    List<JoueurResponseDTO> getJoueursBlesses();
    Page<JoueurResponseDTO> searchJoueurs(
            String nom,
            Poste poste,
            Situation situation,
            Long equipeId,
            int page,
            int size,
            String sortBy,
            String sortDir);
}