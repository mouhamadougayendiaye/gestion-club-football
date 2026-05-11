package com.example.gestionclubfootball.service.equipe;

import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeRequestDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.entraineur.EntraineurMapper;
import com.example.gestionclubfootball.mapper.equipe.EquipeMapper;
import com.example.gestionclubfootball.mapper.joueur.JoueurMapper;
import com.example.gestionclubfootball.repository.equipe.EquipeRepository;
import com.example.gestionclubfootball.specification.EquipeSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class EquipeServiceImpl implements EquipeService {

    private final EquipeRepository equipeRepository;
    private final EquipeMapper equipeMapper;
    private final JoueurMapper joueurMapper;
    private final EntraineurMapper entraineurMapper;

    @Override
    public List<EquipeResponseDTO> getAllEquipes() {
        log.info("Récupération de toutes les équipes");
        return equipeRepository.findAll()
                .stream()
                .map(equipeMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EquipeResponseDTO getEquipeById(Long id) {
        log.info("Récupération de l'équipe avec l'id {}", id);
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Equipe avec l'id " + id + " introuvable");
                });
        return equipeMapper.toResponseDTO(equipe);
    }

    @Override
    public EquipeResponseDTO createEquipe(EquipeRequestDTO equipeRequestDTO) {
        log.info("Création d'une nouvelle équipe : {}", equipeRequestDTO.getNom());
        try {

            Equipe equipe = equipeMapper.toEntity(equipeRequestDTO);
            Equipe saved = equipeRepository.save(equipe);
            log.info("Equipe créée avec succès : {}", saved.getId());
            return equipeMapper.toResponseDTO(saved);
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'équipe : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la création de l'équipe");
        }
    }

    @Override
    public EquipeResponseDTO updateEquipe(Long id, EquipeRequestDTO equipeRequestDTO) {
        log.info("Mise à jour de l'équipe avec l'id {}", id);
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Equipe avec l'id " + id + " introuvable");
                });
        equipe.setNom(equipeRequestDTO.getNom());
        equipe.setAnneeCreation(equipeRequestDTO.getAnneeCreation());
        equipe.setCategorie(equipeRequestDTO.getCategorie());
        try {
            Equipe updated = equipeRepository.save(equipe);
            log.info("Equipe mise à jour avec succès : {}", updated.getId());
            return equipeMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour de l'équipe : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour de l'équipe");
        }
    }

    @Override
    public void deleteEquipe(Long id) {
        log.info("Suppression de l'équipe avec l'id {}", id);
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Equipe avec l'id " + id + " introuvable");
                });
        try {
            equipeRepository.delete(equipe);
            log.info("Equipe avec l'id {} supprimée avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'équipe : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression de l'équipe");
        }
    }

    @Override
    public List<EquipeResponseDTO> getEquipesByCategorie(Categorie categorie) {
        log.info("Récupération des équipes par catégorie : {}", categorie);
        List<EquipeResponseDTO> equipes = equipeRepository.findByCategorie(categorie)
                .stream()
                .map(equipeMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (equipes.isEmpty()) {
            log.error("Aucune équipe trouvée pour la catégorie : {}", categorie);
        }
        return equipes;
    }

    @Override
    public List<JoueurResponseDTO> getJoueursByEquipe(Long equipeId) {
        log.info("Récupération des joueurs de l'équipe avec l'id {}", equipeId);
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", equipeId);
                    return new ResourceNotFoundException("Equipe avec l'id " + equipeId + " introuvable");
                });
        return equipe.getJoueurs()
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EntraineurResponseDTO> getEntraineursByEquipe(Long equipeId) {
        log.info("Récupération des entraîneurs de l'équipe avec l'id {}", equipeId);
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", equipeId);
                    return new ResourceNotFoundException("Equipe avec l'id " + equipeId + " introuvable");
                });
        return equipe.getEntraineurs()
                .stream()
                .map(entraineurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    @Override
    public Page<EquipeResponseDTO> searchEquipes(
            String nom,
            Categorie categorie,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        log.info("Recherche des équipes — nom:{} categorie:{}", nom, categorie);

        List<String> champsAutorises = List.of("nom", "anneeCreation", "categorie");
        if (!champsAutorises.contains(sortBy)) {
            log.error("Champ de tri invalide : {}", sortBy);
            throw new BadRequestException("Champ de tri invalide : " + sortBy + ". Champs autorisés : " + champsAutorises);
        }

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return equipeRepository.findAll(
                EquipeSpecification.filtrer(nom, categorie),
                pageable
        ).map(equipeMapper::toResponseDTO);
    }
}