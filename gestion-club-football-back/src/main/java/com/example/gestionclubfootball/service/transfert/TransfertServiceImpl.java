package com.example.gestionclubfootball.service.transfert;

import com.example.gestionclubfootball.dto.transfert.TransfertRequestDTO;
import com.example.gestionclubfootball.dto.transfert.TransfertResponseDTO;
import com.example.gestionclubfootball.entity.transfert.Transfert;
import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import com.example.gestionclubfootball.exception.BadRequestException;
import com.example.gestionclubfootball.exception.ResourceNotFoundException;
import com.example.gestionclubfootball.mapper.transfert.TransfertMapper;
import com.example.gestionclubfootball.repository.transfert.TransfertRepository;
import com.example.gestionclubfootball.specification.TransfertSpecification;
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
public class TransfertServiceImpl implements TransfertService {

    private final TransfertRepository transfertRepository;
    private final TransfertMapper transfertMapper;

    @Override
    public List<TransfertResponseDTO> getAllTransferts() {
        log.info("Récupération de tous les transferts");
        return transfertRepository.findAll()
                .stream()
                .map(transfertMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TransfertResponseDTO getTransfertById(Long id) {
        log.info("Récupération du transfert avec l'id {}", id);
        Transfert transfert = transfertRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Transfert avec l'id {} introuvable", id);
                    return new ResourceNotFoundException("Transfert avec l'id " + id + " introuvable");
                });
        return transfertMapper.toResponseDTO(transfert);
    }

    @Override
    public TransfertResponseDTO createTransfert(TransfertRequestDTO transfertRequestDTO) {
        validerCoherenceTransfert(transfertRequestDTO);
        log.info("Création d'un nouveau transfert pour le joueur avec l'id {}", transfertRequestDTO.getJoueurId());
        Transfert transfert = transfertMapper.toEntity(transfertRequestDTO);
        Transfert saved = transfertRepository.save(transfert);
        log.info("Transfert créé avec succès : {}", saved.getId());
        return transfertMapper.toResponseDTO(saved);
    }

    @Override
    public TransfertResponseDTO updateTransfert(Long id, TransfertRequestDTO transfertRequestDTO) {
        validerCoherenceTransfert(transfertRequestDTO);
        log.info("Mise à jour du transfert avec l'id {}", id);
        Transfert transfert = transfertRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Transfert avec l'id {} introuvable pour mise à jour", id);
                    return new ResourceNotFoundException("Transfert avec l'id " + id + " introuvable");
                });
        transfert.setDateTransfert(transfertRequestDTO.getDateTransfert());
        transfert.setMontant(transfertRequestDTO.getMontant());
        transfert.setClubDestination(transfertRequestDTO.getClubDestination());
        transfert.setDuree(transfertRequestDTO.getDuree());
        transfert.setType(transfertRequestDTO.getType());
        Transfert updated = transfertRepository.save(transfert);
        log.info("Transfert mis à jour avec succès : {}", updated.getId());
        return transfertMapper.toResponseDTO(updated);
    }

    // ========================================================================
    // Validations metier centralisees
    // ========================================================================

    /**
     * Verifie la coherence d'un transfert :
     *   - dateTransfert ne peut pas etre dans le futur (un transfert futur n'a pas de sens metier)
     *   - VENTE = transfert definitif -> duree doit etre 0 (sinon incoherence)
     */
    private void validerCoherenceTransfert(TransfertRequestDTO dto) {
        if (dto.getDateTransfert() != null && dto.getDateTransfert().isAfter(LocalDate.now())) {
            throw new BadRequestException("La date du transfert ne peut pas etre dans le futur");
        }
        if (dto.getType() == TypeTransfert.VENTE && dto.getDuree() > 0) {
            throw new BadRequestException("Un transfert de type VENTE est definitif : la duree doit etre 0");
        }
    }

    @Override
    public void deleteTransfert(Long id) {
        log.info("Suppression du transfert avec l'id {}", id);
        Transfert transfert = transfertRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Transfert avec l'id {} introuvable pour suppression", id);
                    return new ResourceNotFoundException("Transfert avec l'id " + id + " introuvable");
                });
        try {
            transfertRepository.delete(transfert);
            log.info("Transfert avec l'id {} supprimé avec succès", id);
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du transfert : {}", e.getMessage());
            throw new BadRequestException("Erreur lors de la suppression du transfert");
        }
    }

    @Override
    public List<TransfertResponseDTO> getTransfertsByJoueur(Long joueurId) {
        log.info("Récupération des transferts du joueur avec l'id {}", joueurId);
        List<TransfertResponseDTO> transferts = transfertRepository.findByJoueurId(joueurId)
                .stream()
                .map(transfertMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (transferts.isEmpty()) {
            log.error("Aucun transfert trouvé pour le joueur avec l'id {}", joueurId);
        }
        return transferts;
    }

    @Override
    public List<TransfertResponseDTO> getTransfertsByType(TypeTransfert type) {
        log.info("Récupération des transferts par type : {}", type);
        List<TransfertResponseDTO> transferts = transfertRepository.findByType(type)
                .stream()
                .map(transfertMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (transferts.isEmpty()) {
            log.error("Aucun transfert trouvé pour le type : {}", type);
        }
        return transferts;
    }

    @Override
    public List<TransfertResponseDTO> getTransfertsByClubDestination(String clubDestination) {
        log.info("Récupération des transferts vers le club : {}", clubDestination);
        List<TransfertResponseDTO> transferts = transfertRepository.findByClubDestination(clubDestination)
                .stream()
                .map(transfertMapper::toResponseDTO)
                .collect(Collectors.toList());
        if (transferts.isEmpty()) {
            log.error("Aucun transfert trouvé pour le club : {}", clubDestination);
        }
        return transferts;
    }

    @Override
    public Page<TransfertResponseDTO> searchTransferts(
            TypeTransfert type,
            String clubDestination,
            LocalDate dateDebut,
            LocalDate dateFin,
            Long joueurId,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        log.info("Recherche des transferts — type:{} club:{} joueurId:{}", type, clubDestination, joueurId);

        List<String> champsAutorises = List.of("dateTransfert", "montant", "clubDestination", "type", "duree");
        if (!champsAutorises.contains(sortBy)) {
            log.error("Champ de tri invalide : {}", sortBy);
            throw new BadRequestException("Champ de tri invalide : " + sortBy + ". Champs autorisés : " + champsAutorises);
        }

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return transfertRepository.findAll(
                TransfertSpecification.filtrer(type, clubDestination, dateDebut, dateFin, joueurId),
                pageable
        ).map(transfertMapper::toResponseDTO);
    }
}