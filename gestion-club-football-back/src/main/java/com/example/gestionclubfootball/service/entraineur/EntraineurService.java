package com.example.gestionclubfootball.service.entraineur;

import com.example.gestionclubfootball.dto.entraineur.EntraineurRequestDTO;
import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.enums.staff.Specialite;

import java.util.List;

public interface EntraineurService {
    List<EntraineurResponseDTO> getAllEntraineurs();
    EntraineurResponseDTO getEntraineurById(Long id);
    EntraineurResponseDTO createEntraineur(EntraineurRequestDTO entraineurRequestDTO);
    EntraineurResponseDTO updateEntraineur(Long id, EntraineurRequestDTO entraineurRequestDTO);
    EntraineurResponseDTO ajouterJoueur(Long entraineurId, Long joueurId);
    EntraineurResponseDTO retirerJoueur(Long entraineurId, Long joueurId);
    void deleteEntraineur(Long id);
    List<EntraineurResponseDTO> getEntraineursByEquipe(Long equipeId);
    List<EntraineurResponseDTO> getEntraineursBySpecialite(Specialite specialite);
    List<JoueurResponseDTO> getJoueursByEntraineur(Long entraineurId);
    List<MatchResponseDTO> getMatchsByEntraineur(Long entraineurId);
}