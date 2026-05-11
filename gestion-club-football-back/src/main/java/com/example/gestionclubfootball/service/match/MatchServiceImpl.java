package com.example.gestionclubfootball.service.match;

import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.match.MatchRequestDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.equipe.EquipeMapper;
import com.example.gestionclubfootball.mapper.joueur.JoueurMapper;
import com.example.gestionclubfootball.mapper.match.MatchMapper;
import com.example.gestionclubfootball.repository.entraineur.EntraineurRepository;
import com.example.gestionclubfootball.repository.equipe.EquipeRepository;
import com.example.gestionclubfootball.repository.joueur.JoueurRepository;
import com.example.gestionclubfootball.repository.match.MatchRepository;
import com.example.gestionclubfootball.specification.MatchSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final MatchMapper matchMapper;
    private final JoueurMapper joueurMapper;
    private final EquipeMapper equipeMapper;
    private final JoueurRepository joueurRepository;
    private final EquipeRepository equipeRepository;
    private final EntraineurRepository entraineurRepository;

    @Override
    public List<MatchResponseDTO> getAllMatchs() {
        log.info("Récupération de tous les matchs");
        return matchRepository.findAll()
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MatchResponseDTO getMatchById(Long id) {
        log.info("Récupération du match avec l'id {}", id);
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Match avec l'id " + id + " introuvable");
                });
        return matchMapper.toResponseDTO(match);
    }

    @Override
    public MatchResponseDTO createMatch(MatchRequestDTO matchRequestDTO) {
        validerCoherenceDateStatut(matchRequestDTO.getDateMatch(), matchRequestDTO.getStatut());
        log.info("Création d'un nouveau match au lieu : {}", matchRequestDTO.getLieu());

        entraineurRepository.findById(matchRequestDTO.getEntraineurId())
                .orElseThrow(() -> {
                    log.error("Entraîneur avec l'id {} introuvable", matchRequestDTO.getEntraineurId());
                    return new ResourceNotFoundException("Entraîneur avec l'id " + matchRequestDTO.getEntraineurId() + " introuvable");
                });

        Match match = matchMapper.toEntity(matchRequestDTO);
        Match saved = matchRepository.save(match);
        log.info("Match créé avec succès : {}", saved.getId());
        return matchMapper.toResponseDTO(saved);
    }

    @Override
    public MatchResponseDTO updateMatch(Long id, MatchRequestDTO matchRequestDTO) {
        validerCoherenceDateStatut(matchRequestDTO.getDateMatch(), matchRequestDTO.getStatut());
        log.info("Mise à jour du match avec l'id {}", id);
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Match avec l'id " + id + " introuvable");
                });
        match.setDateMatch(matchRequestDTO.getDateMatch());
        match.setLieu(matchRequestDTO.getLieu());
        match.setStatut(matchRequestDTO.getStatut());
        match.setTypeMatch(matchRequestDTO.getTypeMatch());
        try {
            Match updated = matchRepository.save(match);
            log.info("Match mis à jour avec succès : {}", updated.getId());
            return matchMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du match : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour du match");
        }
    }

    @Override
    public void deleteMatch(Long id) {
        log.info("Suppression du match avec l'id {}", id);
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Match avec l'id " + id + " introuvable");
                });
        try {
            matchRepository.delete(match);
            log.info("Match avec l'id {} supprimé avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du match : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression du match");
        }
    }

    @Override
    public List<MatchResponseDTO> getMatchsByStatut(StatutMatch statut) {
        log.info("Récupération des matchs par statut : {}", statut);
        List<MatchResponseDTO> matchs = matchRepository.findByStatut(statut)
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (matchs.isEmpty()) {
            log.error("Aucun match trouvé pour le statut : {}", statut);
        }
        return matchs;
    }

    @Override
    public List<MatchResponseDTO> getMatchsByTypeMatch(TypeMatch typeMatch) {
        log.info("Récupération des matchs par type : {}", typeMatch);
        List<MatchResponseDTO> matchs = matchRepository.findByTypeMatch(typeMatch)
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (matchs.isEmpty()) {
            log.error("Aucun match trouvé pour le type : {}", typeMatch);
        }
        return matchs;
    }

    @Override
    public List<MatchResponseDTO> getMatchsByLieu(String lieu) {
        log.info("Récupération des matchs par lieu : {}", lieu);
        List<MatchResponseDTO> matchs = matchRepository.findByLieu(lieu)
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (matchs.isEmpty()) {
            log.error("Aucun match trouvé pour le lieu : {}", lieu);
        }
        return matchs;
    }

    @Override
    public List<MatchResponseDTO> getMatchsByDate(LocalDate dateMatch) {
        log.info("Récupération des matchs par date : {}", dateMatch);
        List<MatchResponseDTO> matchs = matchRepository.findByDateMatch(dateMatch)
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (matchs.isEmpty()) {
            log.error("Aucun match trouvé pour la date : {}", dateMatch);
        }
        return matchs;
    }

    @Override
    public List<MatchResponseDTO> getMatchsAVenir() {
        log.info("Récupération des matchs à venir");
        List<MatchResponseDTO> matchs = matchRepository.findByDateMatchAfterAndStatutNot(LocalDate.now(), StatutMatch.TERMINE)
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (matchs.isEmpty()) {
            log.error("Aucun match à venir trouvé");
        }
        return matchs;
    }

    @Override
    public List<MatchResponseDTO> getMatchsPasses() {
        log.info("Récupération des matchs passés");
        List<MatchResponseDTO> matchs = matchRepository.findByDateMatchBefore(LocalDate.now())
                .stream()
                .map(matchMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (matchs.isEmpty()) {
            log.error("Aucun match passé trouvé");
        }
        return matchs;
    }

    @Override
    public MatchResponseDTO updateStatutMatch(Long id, StatutMatch statut) {
        log.info("Mise à jour du statut du match avec l'id {}", id);
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable pour mise à jour du statut", id);
                    return new ResourceNotFoundException("Match avec l'id " + id + " introuvable");
                });
        // On valide aussi le changement de statut isole (pas que la creation/update complete).
        validerCoherenceDateStatut(match.getDateMatch(), statut);
        match.setStatut(statut);
        Match updated = matchRepository.save(match);
        log.info("Statut du match {} mis à jour avec succès : {}", id, statut);
        return matchMapper.toResponseDTO(updated);
    }

    // ========================================================================
    // Validations metier centralisees (factorisation)
    // ========================================================================

    /**
     * Verifie la coherence entre la date d'un match et son statut.
     * Regles :
     *   - PROGRAMME : la date doit etre >= aujourd'hui (un match passe ne peut etre "a venir")
     *   - EN_COURS  : la date doit etre <= aujourd'hui (un match futur ne peut etre en cours)
     *   - TERMINE   : la date doit etre <= aujourd'hui (un match futur ne peut etre termine)
     */
    private void validerCoherenceDateStatut(LocalDate dateMatch, StatutMatch statut) {
        if (dateMatch == null || statut == null) return;
        LocalDate today = LocalDate.now();
        switch (statut) {
            case PROGRAMME:
                if (dateMatch.isBefore(today)) {
                    throw new BadRequestException(
                            "Un match avec une date passee ne peut pas avoir le statut PROGRAMME");
                }
                break;
            case EN_COURS:
                if (dateMatch.isAfter(today)) {
                    throw new BadRequestException(
                            "Un match avec une date future ne peut pas etre EN_COURS");
                }
                break;
            case TERMINE:
                if (dateMatch.isAfter(today)) {
                    throw new BadRequestException(
                            "Un match avec une date future ne peut pas etre TERMINE");
                }
                break;
        }
    }

    @Override
    public List<JoueurResponseDTO> getJoueursByMatch(Long matchId) {
        log.info("Récupération des joueurs du match avec l'id {}", matchId);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Match avec l'id " + matchId + " introuvable");
                });
        return match.getJoueurs()
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeResponseDTO> getEquipesByMatch(Long matchId) {
        log.info("Récupération des équipes du match avec l'id {}", matchId);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Match avec l'id " + matchId + " introuvable");
                });
        return match.getEquipes()
                .stream()
                .map(equipeMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    @Override
    public MatchResponseDTO ajouterJoueur(Long matchId, Long joueurId) {
        log.info("Association du joueur {} au match {}", joueurId, matchId);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Match avec l'id " + matchId + " introuvable");
                });
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", joueurId);
                    return new ResourceNotFoundException("Joueur avec l'id " + joueurId + " introuvable");
                });
        joueur.getMatchs().add(match);
        joueurRepository.save(joueur);
        return matchMapper.toResponseDTO(matchRepository.save(match));
    }

    @Override
    public MatchResponseDTO retirerJoueur(Long matchId, Long joueurId) {
        log.info("Dissociation du joueur {} du match {}", joueurId, matchId);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Match avec l'id " + matchId + " introuvable");
                });
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", joueurId);
                    return new ResourceNotFoundException("Joueur avec l'id " + joueurId + " introuvable");
                });
        joueur.getMatchs().remove(match);
        joueurRepository.save(joueur);
        return matchMapper.toResponseDTO(matchRepository.save(match));
    }

    @Override
    public MatchResponseDTO ajouterEquipe(Long matchId, Long equipeId) {
        log.info("Association de l'équipe {} au match {}", equipeId, matchId);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Match avec l'id " + matchId + " introuvable");
                });
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", equipeId);
                    return new ResourceNotFoundException("Equipe avec l'id " + equipeId + " introuvable");
                });
        equipe.getMatches().add(match);
        equipeRepository.save(equipe);
        return matchMapper.toResponseDTO(matchRepository.save(match));
    }

    @Override
    public MatchResponseDTO retirerEquipe(Long matchId, Long equipeId) {
        log.info("Dissociation de l'équipe {} du match {}", equipeId, matchId);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> {
                    log.error("Match avec l'id {} introuvable", matchId);
                    return new ResourceNotFoundException("Match avec l'id " + matchId + " introuvable");
                });
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", equipeId);
                    return new ResourceNotFoundException("Equipe avec l'id " + equipeId + " introuvable");
                });
        equipe.getMatches().remove(match);
        equipeRepository.save(equipe);
        return matchMapper.toResponseDTO(matchRepository.save(match));
    }

    @Override
    public Page<MatchResponseDTO> searchMatchs(
            String lieu,
            StatutMatch statut,
            TypeMatch typeMatch,
            LocalDate dateDebut,
            LocalDate dateFin,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        log.info("Recherche des matchs — lieu:{} statut:{} typeMatch:{} dateDebut:{} dateFin:{}", lieu, statut, typeMatch, dateDebut, dateFin);

        List<String> champsAutorises = List.of("dateMatch", "lieu", "statut", "typeMatch");
        if (!champsAutorises.contains(sortBy)) {
            log.error("Champ de tri invalide : {}", sortBy);
            throw new BadRequestException("Champ de tri invalide : " + sortBy + ". Champs autorisés : " + champsAutorises);
        }

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return matchRepository.findAll(
                MatchSpecification.filtrer(lieu, statut, typeMatch, dateDebut, dateFin),
                pageable
        ).map(matchMapper::toResponseDTO);
    }
}