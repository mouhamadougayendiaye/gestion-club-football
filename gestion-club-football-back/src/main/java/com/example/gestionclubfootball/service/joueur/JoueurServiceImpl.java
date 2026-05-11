package com.example.gestionclubfootball.service.joueur;

import com.example.gestionclubfootball.dto.joueur.JoueurRequestDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ConflictException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.joueur.JoueurMapper;
import com.example.gestionclubfootball.repository.equipe.EquipeRepository;
import com.example.gestionclubfootball.repository.joueur.JoueurRepository;
import com.example.gestionclubfootball.specification.JoueurSpecification;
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
public class JoueurServiceImpl implements JoueurService {

    private final JoueurRepository joueurRepository;
    private final JoueurMapper joueurMapper;
    private final EquipeRepository equipeRepository;

    @Override
    public Page<JoueurResponseDTO> getAllJoueurs(int page, int size, String sortBy, String sortDir) {
        log.info("Récupération de tous les joueurs page {} size {} sortBy {} sortDir {}", page, size, sortBy, sortDir);
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return joueurRepository.findAll(pageable)
                .map(joueurMapper::toResponseDTO);
    }

    @Override
    public JoueurResponseDTO getJoueurById(Long id) {
        log.info("Récupération du joueur avec l'id {}", id);
        Joueur joueur = joueurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Joueur avec l'id " + id + " introuvable");
                });
        return joueurMapper.toResponseDTO(joueur);
    }

    @Override
    public JoueurResponseDTO createJoueur(JoueurRequestDTO joueurRequestDTO) {
        log.info("Création d'un nouveau joueur : {}", joueurRequestDTO.getNom());
        equipeRepository.findById(joueurRequestDTO.getEquipeId())
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", joueurRequestDTO.getEquipeId());
                    return new ResourceNotFoundException("Equipe avec l'id " + joueurRequestDTO.getEquipeId() + " introuvable");
                });
        // Check unicite numero dans l'equipe AVANT save : message clair pour l'utilisateur.
        // (La contrainte BDD reste le filet de securite en cas de race condition.)
        if (joueurRepository.existsByNumeroAndEquipeId(joueurRequestDTO.getNumero(), joueurRequestDTO.getEquipeId())) {
            throw new ConflictException("Le numero " + joueurRequestDTO.getNumero() + " est deja utilise dans cette equipe");
        }
        Joueur joueur = joueurMapper.toEntity(joueurRequestDTO);
        Joueur saved = joueurRepository.save(joueur);
        log.info("Joueur créé avec succès : {}", saved.getId());
        return joueurMapper.toResponseDTO(saved);
    }

    @Override
    public JoueurResponseDTO updateJoueur(Long id, JoueurRequestDTO joueurRequestDTO) {
        log.info("Mise à jour du joueur avec l'id {}", id);
        Joueur joueur = joueurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Joueur avec l'id " + id + " introuvable");
                });
        // L'equipe peut changer en update -> on verifie qu'elle existe.
        equipeRepository.findById(joueurRequestDTO.getEquipeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipe avec l'id " + joueurRequestDTO.getEquipeId() + " introuvable"));
        // Check unicite numero, mais EXCLURE le joueur en cours d'edition (sinon il se bloquerait lui-meme).
        if (joueurRepository.existsByNumeroAndEquipeIdAndIdNot(
                joueurRequestDTO.getNumero(), joueurRequestDTO.getEquipeId(), id)) {
            throw new ConflictException("Le numero " + joueurRequestDTO.getNumero() + " est deja utilise dans cette equipe");
        }
        joueur.setNom(joueurRequestDTO.getNom());
        joueur.setPrenom(joueurRequestDTO.getPrenom());
        joueur.setNationalite(joueurRequestDTO.getNationalite());
        joueur.setAge(joueurRequestDTO.getAge());
        joueur.setNumero(joueurRequestDTO.getNumero());
        joueur.setPoste(joueurRequestDTO.getPoste());
        joueur.setSituation(joueurRequestDTO.getSituation());
        // Reaffecter l'equipe (peut changer entre creation et update).
        joueur.setEquipe(equipeRepository.getReferenceById(joueurRequestDTO.getEquipeId()));
        Joueur updated = joueurRepository.save(joueur);
        log.info("Joueur mis à jour avec succès : {}", updated.getId());
        return joueurMapper.toResponseDTO(updated);
    }

    @Override
    public void deleteJoueur(Long id) {
        log.info("Suppression du joueur avec l'id {}", id);
        Joueur joueur = joueurRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Joueur avec l'id " + id + " introuvable");
                });
        try {
            joueurRepository.delete(joueur);
            log.info("Joueur avec l'id {} supprimé avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du joueur : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression du joueur");
        }
    }

    @Override
    public List<JoueurResponseDTO> getJoueursByPoste(Poste poste) {
        log.info("Récupération des joueurs par poste : {}", poste);
        List<JoueurResponseDTO> joueurs = joueurRepository.findByPoste(poste)
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (joueurs.isEmpty()) {
            log.error("Aucun joueur trouvé pour le poste : {}", poste);
        }
        return joueurs;
    }

    @Override
    public List<JoueurResponseDTO> getJoueursBySituation(Situation situation) {
        log.info("Récupération des joueurs par situation : {}", situation);
        List<JoueurResponseDTO> joueurs = joueurRepository.findBySituation(situation)
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (joueurs.isEmpty()) {
            log.error("Aucun joueur trouvé pour la situation : {}", situation);
        }
        return joueurs;
    }

    @Override
    public List<JoueurResponseDTO> getJoueursByEquipe(Long equipeId) {
        log.info("Récupération des joueurs de l'équipe avec l'id {}", equipeId);
        List<JoueurResponseDTO> joueurs = joueurRepository.findByEquipeId(equipeId)
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (joueurs.isEmpty()) {
            log.error("Aucun joueur trouvé pour l'équipe avec l'id : {}", equipeId);
        }
        return joueurs;
    }

    @Override
    public List<JoueurResponseDTO> getJoueursBlesses() {
        log.info("Récupération des joueurs blessés");
        List<JoueurResponseDTO> joueurs = joueurRepository.findBySituation(Situation.BLESSE)
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (joueurs.isEmpty()) {
            log.error("Aucun joueur blessé trouvé");
        }
        return joueurs;
    }

    @Override
    public Page<JoueurResponseDTO> searchJoueurs(
            String nom,
            Poste poste,
            Situation situation,
            Long equipeId,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        log.info("Recherche des joueurs - nom:{} poste:{} situation:{} equipeId:{}", nom, poste, situation, equipeId);
        List<String> champsAutorises = List.of("nom", "poste", "situation", "equipeId");
        if (!champsAutorises.contains(sortBy)) {
            log.error("Champ de tri invalide : {}", sortBy);
            throw new BadRequestException("Champ de tri invalide : " + sortBy + ". Champ autorisés : " + champsAutorises);
        }
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return joueurRepository.findAll(
                JoueurSpecification.filtrer(nom, poste, situation, equipeId),
                pageable
        ).map(joueurMapper::toResponseDTO);
    }
}