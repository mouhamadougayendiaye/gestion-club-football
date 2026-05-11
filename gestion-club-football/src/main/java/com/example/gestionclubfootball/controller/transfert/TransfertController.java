package com.example.gestionclubfootball.controller.transfert;

import com.example.gestionclubfootball.dto.transfert.TransfertRequestDTO;
import com.example.gestionclubfootball.dto.transfert.TransfertResponseDTO;
import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import com.example.gestionclubfootball.service.transfert.TransfertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transferts")
@RequiredArgsConstructor
@Tag(name = "Transferts", description = "Gestion des transferts")
public class TransfertController {

    private final TransfertService transfertService;

    @GetMapping
    @Operation(summary = "Récupérer tous les transferts")
    public ResponseEntity<List<TransfertResponseDTO>> getAllTransferts() {
        return ResponseEntity.ok(transfertService.getAllTransferts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un transfert par son id")
    public ResponseEntity<TransfertResponseDTO> getTransfertById(@PathVariable Long id) {
        return ResponseEntity.ok(transfertService.getTransfertById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau transfert")
    public ResponseEntity<TransfertResponseDTO> createTransfert(@Valid @RequestBody TransfertRequestDTO transfertRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transfertService.createTransfert(transfertRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un transfert")
    public ResponseEntity<TransfertResponseDTO> updateTransfert(@PathVariable Long id, @Valid @RequestBody TransfertRequestDTO transfertRequestDTO) {
        return ResponseEntity.ok(transfertService.updateTransfert(id, transfertRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un transfert")
    public ResponseEntity<Void> deleteTransfert(@PathVariable Long id) {
        transfertService.deleteTransfert(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/joueur/{joueurId}")
    @Operation(summary = "Récupérer les transferts d'un joueur")
    public ResponseEntity<List<TransfertResponseDTO>> getTransfertsByJoueur(@PathVariable Long joueurId) {
        return ResponseEntity.ok(transfertService.getTransfertsByJoueur(joueurId));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Récupérer les transferts par type")
    public ResponseEntity<List<TransfertResponseDTO>> getTransfertsByType(@PathVariable TypeTransfert type) {
        return ResponseEntity.ok(transfertService.getTransfertsByType(type));
    }

    @GetMapping("/club/{clubDestination}")
    @Operation(summary = "Récupérer les transferts par club de destination")
    public ResponseEntity<List<TransfertResponseDTO>> getTransfertsByClubDestination(@PathVariable String clubDestination) {
        return ResponseEntity.ok(transfertService.getTransfertsByClubDestination(clubDestination));
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche avancée des transferts")
    public ResponseEntity<Page<TransfertResponseDTO>> searchTransferts(
            @RequestParam(required = false) TypeTransfert type,
            @RequestParam(required = false) String clubDestination,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(required = false) Long joueurId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateTransfert") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(transfertService.searchTransferts(
                type, clubDestination, dateDebut, dateFin, joueurId, page, size, sortBy, sortDir));
    }
}