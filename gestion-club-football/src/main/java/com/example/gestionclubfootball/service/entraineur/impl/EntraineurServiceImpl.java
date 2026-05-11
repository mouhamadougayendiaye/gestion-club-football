package com.example.gestionclubfootball.service.entraineur.impl;

import com.example.gestionclubfootball.dto.entraineur.EntraineurRequestDTO;
import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.entity.entraineur.Entraineur;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.enums.staff.Specialite;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.entraineur.EntraineurMapper;
import com.example.gestionclubfootball.mapper.joueur.JoueurMapper;
import com.example.gestionclubfootball.mapper.match.MatchMapper;
import com.example.gestionclubfootball.repository.entraineur.EntraineurRepository;
import com.example.gestionclubfootball.repository.equipe.EquipeRepository;
import com.example.gestionclubfootball.repository.joueur.JoueurRepository;
import com.example.gestionclubfootball.service.entraineur.EntraineurService;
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
public class EntraineurServiceImpl implements EntraineurService {

    private final EntraineurRepository entraineurRepository;
    private final EntraineurMapper entraineurMapper;
    private final JoueurMapper joueurMapper;
    private final MatchMapper matchMapper;
    private final EquipeRepository equipeRepository;
    private final JoueurRepository joueurRepository;

    @Override
    public List<EntraineurResponseDTO> getAllEntraineurs() {
        log.info("Récupération de tous les entraîneurs");
        return entraineurRepository.findAll()
                .stream()
                .map(entraineurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EntraineurResponseDTO getEntraineurById(Long id) {
        log.info("Récupération de l'entraîneur avec l'id {}", id);
        Entraineur entraineur = entraineurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + id + " introuvable");
                });
        return entraineurMapper.toResponseDTO(entraineur);
    }

    @Override
    public EntraineurResponseDTO createEntraineur(EntraineurRequestDTO entraineurRequestDTO) {
        log.info("Création d'un nouvel entraîneur : {}", entraineurRequestDTO.getNom());
        equipeRepository.findById(entraineurRequestDTO.getEquipeId())
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", entraineurRequestDTO.getEquipeId());
                    return new ResourceNotFoundException("Equipe avec l'id " + entraineurRequestDTO.getEquipeId() + " introuvable");
                });
            Entraineur entraineur = entraineurMapper.toEntity(entraineurRequestDTO);
            Entraineur saved = entraineurRepository.save(entraineur);
            log.info("Entraîneur créé avec succès : {}", saved.getId());
            return entraineurMapper.toResponseDTO(saved);
    }

    @Override
    public EntraineurResponseDTO updateEntraineur(Long id, EntraineurRequestDTO entraineurRequestDTO) {
        log.info("Mise à jour de l'entraîneur avec l'id {}", id);
        Entraineur entraineur = entraineurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + id + " introuvable");
                });
        entraineur.setNom(entraineurRequestDTO.getNom());
        entraineur.setPrenom(entraineurRequestDTO.getPrenom());
        entraineur.setDateEmbauche(entraineurRequestDTO.getDateEmbauche());
        entraineur.setSpecialite(entraineurRequestDTO.getSpecialite());
        try {
            Entraineur updated = entraineurRepository.save(entraineur);
            log.info("Entraîneur mis à jour avec succès : {}", updated.getId());
            return entraineurMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l'entraîneur : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour de l'entraîneur");
        }
    }

    @Override
    public void deleteEntraineur(Long id) {
        log.info("Suppression de l'entraîneur avec l'id {}", id);
        Entraineur entraineur = entraineurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + id + " introuvable");
                });
        try {
            entraineurRepository.delete(entraineur);
            log.info("Entraîneur avec l'id {} supprimé avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'entraîneur : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression de l'entraîneur");
        }
    }

    @Override
    public List<EntraineurResponseDTO> getEntraineursByEquipe(Long equipeId) {
        log.info("Récupération des entraîneurs de l'équipe avec l'id {}", equipeId);
        List<EntraineurResponseDTO> entraineurs = entraineurRepository.findByEquipeId(equipeId)
                .stream()
                .map(entraineurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (entraineurs.isEmpty()) {
            log.error("Aucun entraîneur trouvé pour l'équipe avec l'id {}", equipeId);
        }
        return entraineurs;
    }

    @Override
    public List<EntraineurResponseDTO> getEntraineursBySpecialite(Specialite specialite) {
        log.info("Récupération des entraîneurs par spécialité : {}", specialite);
        List<EntraineurResponseDTO> entraineurs = entraineurRepository.findBySpecialite(specialite)
                .stream()
                .map(entraineurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (entraineurs.isEmpty()) {
            log.error("Aucun entraîneur trouvé pour la spécialité : {}", specialite);
        }
        return entraineurs;
    }

    @Override
    public List<JoueurResponseDTO> getJoueursByEntraineur(Long entraineurId) {
        log.info("Récupération des joueurs de l'entraîneur avec l'id {}", entraineurId);
        Entraineur entraineur = entraineurRepository.findById(entraineurId)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable", entraineurId);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + entraineurId + " introuvable");
                });
        return entraineur.getJoueurs()
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MatchResponseDTO> getMatchsByEntraineur(Long entraineurId) {
        log.info("Récupération des matchs de l'entraîneur avec l'id {}", entraineurId);
        Entraineur entraineur = entraineurRepository.findById(entraineurId)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable", entraineurId);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + entraineurId + " introuvable");
                });
        if (entraineur.getSpecialite() != Specialite.ENTRAINEUR_PRINCIPAL) {
            log.error("L'entraîneur avec l'id {} n'est pas un entraîneur principal", entraineurId);
            throw new BadRequestException("Seul un entraîneur principal peut diriger un match");
        }
        return entraineur.getMatches()
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EntraineurResponseDTO ajouterJoueur(Long entraineurId, Long joueurId) {
        log.info("Association du joueur {} à l'entraîneur {}", joueurId, entraineurId);
        Entraineur entraineur = entraineurRepository.findById(entraineurId)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable", entraineurId);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + entraineurId + " introuvable");
                });
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", joueurId);
                    return new ResourceNotFoundException("Joueur avec l'id " + joueurId + " introuvable");
                });
        joueur.getEntraineurs().add(entraineur);
        joueurRepository.save(joueur);
        return entraineurMapper.toResponseDTO(entraineurRepository.save(entraineur));
    }

    @Override
    public EntraineurResponseDTO retirerJoueur(Long entraineurId, Long joueurId) {
        log.info("Dissociation du joueur {} de l'entraîneur {}", joueurId, entraineurId);
        Entraineur entraineur = entraineurRepository.findById(entraineurId)
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable", entraineurId);
                    return new ResourceNotFoundException("Entraîneur avec l'id " + entraineurId + " introuvable");
                });
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", joueurId);
                    return new ResourceNotFoundException("Joueur avec l'id " + joueurId + " introuvable");
                });
        joueur.getEntraineurs().remove(entraineur);
        joueurRepository.save(joueur);
        return entraineurMapper.toResponseDTO(entraineurRepository.save(entraineur));
    }
}