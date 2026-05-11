package com.example.gestionclubfootball.service.staff;

import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.staff.MedecinRequestDTO;
import com.example.gestionclubfootball.dto.staff.MedecinResponseDTO;
import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.entity.staff.Medecin;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.joueur.JoueurMapper;
import com.example.gestionclubfootball.mapper.staff.MedecinMapper;
import com.example.gestionclubfootball.repository.equipe.EquipeRepository;
import com.example.gestionclubfootball.repository.joueur.JoueurRepository;
import com.example.gestionclubfootball.repository.staff.MedecinRepository;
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
public class MedecinServiceImpl implements MedecinService {

    private final MedecinRepository medecinRepository;
    private final MedecinMapper medecinMapper;
    private final JoueurMapper joueurMapper;
    private final JoueurRepository joueurRepository;
    private final EquipeRepository equipeRepository;

    @Override
    public List<MedecinResponseDTO> getAllMedecins() {
        log.info("Récupération de tous les médecins");
        return medecinRepository.findAll()
                .stream()
                .map(medecinMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MedecinResponseDTO getMedecinById(Long id) {
        log.info("Récupération du médecin avec l'id {}", id);
        Medecin medecin = medecinRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Médecin avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Médecin avec l'id " + id + " introuvable");
                });
        return medecinMapper.toResponseDTO(medecin);
    }

    @Override
    public MedecinResponseDTO createMedecin(MedecinRequestDTO medecinRequestDTO) {
        log.info("Création d'un nouveau médecin : {}", medecinRequestDTO.getNom());
        equipeRepository.findById(medecinRequestDTO.getEquipeId())
                .orElseThrow(() -> {
                    log.error("Equipe avec l'id {} introuvable", medecinRequestDTO.getEquipeId());
                    return new ResourceNotFoundException("Equipe avec l'id " + medecinRequestDTO.getEquipeId() + " introuvable");
                });
        try {
            Medecin medecin = medecinMapper.toEntity(medecinRequestDTO);
            Medecin saved = medecinRepository.save(medecin);
            log.info("Médecin créé avec succès : {}", saved.getId());
            return medecinMapper.toResponseDTO(saved);
        } catch (Exception e) {
            log.error("Erreur lors de la création du médecin : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la création du médecin");
        }
    }

    @Override
    public MedecinResponseDTO updateMedecin(Long id, MedecinRequestDTO medecinRequestDTO) {
        log.info("Mise à jour du médecin avec l'id {}", id);
        Medecin medecin = medecinRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Médecin avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Médecin avec l'id " + id + " introuvable");
                });
        medecin.setNom(medecinRequestDTO.getNom());
        medecin.setPrenom(medecinRequestDTO.getPrenom());
        medecin.setSpecialite(medecinRequestDTO.getSpecialite());
        medecin.setNumeroOrdre(medecinRequestDTO.getNumeroOrdre());
        try {
            Medecin updated = medecinRepository.save(medecin);
            log.info("Médecin mis à jour avec succès : {}", updated.getId());
            return medecinMapper.toResponseDTO(updated);
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du médecin : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la mise à jour du médecin");
        }
    }

    @Override
    public void deleteMedecin(Long id) {
        log.info("Suppression du médecin avec l'id {}", id);
        Medecin medecin = medecinRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Médecin avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Médecin avec l'id " + id + " introuvable");
                });
        try {
            medecinRepository.delete(medecin);
            log.info("Médecin avec l'id {} supprimé avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du médecin : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression du médecin");
        }
    }

    @Override
    public List<MedecinResponseDTO> getMedecinsByEquipe(Long equipeId) {
        log.info("Récupération des médecins de l'équipe avec l'id {}", equipeId);
        List<MedecinResponseDTO> medecins = medecinRepository.findByEquipeId(equipeId)
                .stream()
                .map(medecinMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (medecins.isEmpty()) {
            log.error("Aucun médecin trouvé pour l'équipe avec l'id {}", equipeId);
        }
        return medecins;
    }

    @Override
    public List<JoueurResponseDTO> getJoueursByMedecin(Long medecinId) {
        log.info("Récupération des joueurs suivis par le médecin avec l'id {}", medecinId);
        Medecin medecin = medecinRepository.findById(medecinId)
                .orElseThrow(() -> {
                    log.error("Médecin avec l'id {} introuvable", medecinId);
                    return new ResourceNotFoundException("Médecin avec l'id " + medecinId + " introuvable");
                });
        return medecin.getJoueurs()
                .stream()
                .map(joueurMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    @Override
    public MedecinResponseDTO ajouterJoueur(Long medecinId, Long joueurId) {
        log.info("Association du joueur {} au médecin {}", joueurId, medecinId);
        Medecin medecin = medecinRepository.findById(medecinId)
                .orElseThrow(() -> {
                    log.error("Médecin avec l'id {} introuvable", medecinId);
                    return new ResourceNotFoundException("Médecin avec l'id " + medecinId + " introuvable");
                });
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", joueurId);
                    return new ResourceNotFoundException("Joueur avec l'id " + joueurId + " introuvable");
                });
        medecin.getJoueurs().add(joueur);
        return medecinMapper.toResponseDTO(medecinRepository.save(medecin));
    }

    @Override
    public MedecinResponseDTO retirerJoueur(Long medecinId, Long joueurId) {
        log.info("Dissociation du joueur {} du médecin {}", joueurId, medecinId);
        Medecin medecin = medecinRepository.findById(medecinId)
                .orElseThrow(() -> {
                    log.error("Médecin avec l'id {} introuvable", medecinId);
                    return new ResourceNotFoundException("Médecin avec l'id " + medecinId + " introuvable");
                });
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> {
                    log.error("Joueur avec l'id {} introuvable", joueurId);
                    return new ResourceNotFoundException("Joueur avec l'id " + joueurId + " introuvable");
                });
        medecin.getJoueurs().remove(joueur);
        return medecinMapper.toResponseDTO(medecinRepository.save(medecin));
    }
}