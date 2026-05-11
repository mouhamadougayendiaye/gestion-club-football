package com.example.gestionclubfootball.service.equipe;

import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeRequestDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import org.springframework.data.domain.Page;

import java.util.List;

public interface EquipeService {

    List<EquipeResponseDTO> getAllEquipes();
    EquipeResponseDTO getEquipeById(Long id);
    EquipeResponseDTO createEquipe(EquipeRequestDTO equipeRequestDTO);
    EquipeResponseDTO updateEquipe(Long id, EquipeRequestDTO equipeRequestDTO);
    void deleteEquipe(Long id);
    List<EquipeResponseDTO> getEquipesByCategorie(Categorie categorie);
    List<JoueurResponseDTO> getJoueursByEquipe(Long equipeId);
    List<EntraineurResponseDTO> getEntraineursByEquipe(Long equipeId);
    Page<EquipeResponseDTO> searchEquipes(
            String nom,
            Categorie categorie,
            int page,
            int size,
            String sortBy,
            String sortDir);
}