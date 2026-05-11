package com.example.gestionclubfootball.service.staff;

import com.example.gestionclubfootball.dto.staff.AdministrateurRequestDTO;
import com.example.gestionclubfootball.dto.staff.AdministrateurResponseDTO;

import java.util.List;

public interface AdministrateurService {
    List<AdministrateurResponseDTO> getAllAdministrateurs();
    AdministrateurResponseDTO getAdministrateurById(Long id);
    AdministrateurResponseDTO createAdministrateur(AdministrateurRequestDTO administrateurRequestDTO);
    AdministrateurResponseDTO updateAdministrateur(Long id, AdministrateurRequestDTO administrateurRequestDTO);
    void deleteAdministrateur(Long id);
    List<AdministrateurResponseDTO> getAdministrateursByEquipe(Long equipeId);
    List<AdministrateurResponseDTO> getAdministrateursByRole(String role);
}