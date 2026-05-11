package com.example.gestionclubfootball.service.staff;

import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.staff.MedecinRequestDTO;
import com.example.gestionclubfootball.dto.staff.MedecinResponseDTO;

import java.util.List;

public interface MedecinService {
    List<MedecinResponseDTO> getAllMedecins();
    MedecinResponseDTO getMedecinById(Long id);
    MedecinResponseDTO createMedecin(MedecinRequestDTO medecinRequestDTO);
    MedecinResponseDTO updateMedecin(Long id, MedecinRequestDTO medecinRequestDTO);
    MedecinResponseDTO ajouterJoueur(Long medecinId, Long joueurId);
    MedecinResponseDTO retirerJoueur(Long medecinId, Long joueurId);
    void deleteMedecin(Long id);
    List<MedecinResponseDTO> getMedecinsByEquipe(Long equipeId);
    List<JoueurResponseDTO> getJoueursByMedecin(Long medecinId);
}