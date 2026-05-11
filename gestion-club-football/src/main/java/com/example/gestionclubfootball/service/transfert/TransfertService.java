package com.example.gestionclubfootball.service.transfert;

import com.example.gestionclubfootball.dto.transfert.TransfertRequestDTO;
import com.example.gestionclubfootball.dto.transfert.TransfertResponseDTO;
import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface TransfertService {
    List<TransfertResponseDTO> getAllTransferts();
    TransfertResponseDTO getTransfertById(Long id);
    TransfertResponseDTO createTransfert(TransfertRequestDTO transfertRequestDTO);
    TransfertResponseDTO updateTransfert(Long id, TransfertRequestDTO transfertRequestDTO);
    void deleteTransfert(Long id);
    List<TransfertResponseDTO> getTransfertsByJoueur(Long joueurId);
    List<TransfertResponseDTO> getTransfertsByType(TypeTransfert type);
    List<TransfertResponseDTO> getTransfertsByClubDestination(String clubDestination);
    Page<TransfertResponseDTO> searchTransferts(
            TypeTransfert type,
            String clubDestination,
            LocalDate dateDebut,
            LocalDate dateFin,
            Long joueurId,
            int page,
            int size,
            String sortBy,
            String sortDir);
}