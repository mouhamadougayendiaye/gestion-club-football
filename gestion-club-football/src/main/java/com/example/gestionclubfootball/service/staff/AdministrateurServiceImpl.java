package com.example.gestionclubfootball.service.staff;

import com.example.gestionclubfootball.dto.staff.AdministrateurRequestDTO;
import com.example.gestionclubfootball.dto.staff.AdministrateurResponseDTO;
import com.example.gestionclubfootball.entity.staff.Administrateur;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.staff.AdministrateurMapper;
import com.example.gestionclubfootball.repository.equipe.EquipeRepository;
import com.example.gestionclubfootball.repository.staff.AdministrateurRepository;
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
public class AdministrateurServiceImpl implements AdministrateurService {

    private final AdministrateurRepository administrateurRepository;
    private final AdministrateurMapper administrateurMapper;
    private final EquipeRepository equipeRepository;

    @Override
    public List<AdministrateurResponseDTO> getAllAdministrateurs() {
        log.info("Récupération de tous les administrateurs");
        return administrateurRepository.findAll()
                .stream()
                .map(administrateurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AdministrateurResponseDTO getAdministrateurById(Long id) {
        log.info("Récupération de l'administrateur avec l'id {}", id);
        Administrateur administrateur = administrateurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Administrateur avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Administrateur avec l'id " + id + " introuvable");
                });
        return administrateurMapper.toResponseDTO(administrateur);
    }

    @Override
    public AdministrateurResponseDTO createAdministrateur(AdministrateurRequestDTO administrateurRequestDTO) {
        log.info("Création d'un nouvel administrateur : {}", administrateurRequestDTO.getNom());
        equipeRepository.findById(administrateurRequestDTO.getEquipeId())
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", administrateurRequestDTO.getEquipeId());
                    return new ResourceNotFoundException("Equipe avec l'id " + administrateurRequestDTO.getEquipeId() + " introuvable");
                });
        try {
            Administrateur administrateur = administrateurMapper.toEntity(administrateurRequestDTO);
            Administrateur saved = administrateurRepository.save(administrateur);
            log.info("Administrateur créé avec succès : {}", saved.getId());
            return administrateurMapper.toResponseDTO(saved);
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'administrateur : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la création de l'administrateur");
        }
    }

    @Override
    public AdministrateurResponseDTO updateAdministrateur(Long id, AdministrateurRequestDTO administrateurRequestDTO) {
        log.info("Mise à jour de l'administrateur avec l'id {}", id);
        Administrateur administrateur = administrateurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Administrateur avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Administrateur avec l'id " + id + " introuvable");
                });
        administrateur.setNom(administrateurRequestDTO.getNom());
        administrateur.setPrenom(administrateurRequestDTO.getPrenom());
        administrateur.setRole(administrateurRequestDTO.getRole());
        administrateur.setEmail(administrateurRequestDTO.getEmail());
        try {
            Administrateur updated = administrateurRepository.save(administrateur);
            log.info("Administrateur mis à jour avec succès : {}", updated.getId());
            return administrateurMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l'administrateur : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour de l'administrateur");
        }
    }

    @Override
    public void deleteAdministrateur(Long id) {
        log.info("Suppression de l'administrateur avec l'id {}", id);
        Administrateur administrateur = administrateurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Administrateur avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Administrateur avec l'id " + id + " introuvable");
                });
        try {
            administrateurRepository.delete(administrateur);
            log.info("Administrateur avec l'id {} supprimé avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'administrateur : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression de l'administrateur");
        }
    }

    @Override
    public List<AdministrateurResponseDTO> getAdministrateursByEquipe(Long equipeId) {
        log.info("Récupération des administrateurs de l'équipe avec l'id {}", equipeId);
        List<AdministrateurResponseDTO> administrateurs = administrateurRepository.findByEquipeId(equipeId)
                .stream()
                .map(administrateurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (administrateurs.isEmpty()) {
            log.error("Aucun administrateur trouvé pour l'équipe avec l'id {}", equipeId);
        }
        return administrateurs;
    }

    @Override
    public List<AdministrateurResponseDTO> getAdministrateursByRole(String role) {
        log.info("Récupération des administrateurs par rôle : {}", role);
        List<AdministrateurResponseDTO> administrateurs = administrateurRepository.findByRole(role)
                .stream()
                .map(administrateurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (administrateurs.isEmpty()) {
            log.error("Aucun administrateur trouvé pour le rôle : {}", role);
        }
        return administrateurs;
    }
}