package com.example.gestionclubfootball.controller.match;

import com.example.gestionclubfootball.dto.match.StatistiquesRequestDTO;
import com.example.gestionclubfootball.dto.match.StatistiquesResponseDTO;
import com.example.gestionclubfootball.service.match.StatistiquesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
@Tag(name = "Statistiques", description = "Gestion des statistiques")
public class StatistiquesController {

    private final StatistiquesService statistiquesService;

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer des statistiques par son id")
    public ResponseEntity<StatistiquesResponseDTO> getStatistiquesById(@PathVariable Long id) {
        return ResponseEntity.ok(statistiquesService.getStatistiquesById(id));
    }

    @GetMapping("/match/{matchId}")
    @Operation(summary = "Récupérer les statistiques d'un match")
    public ResponseEntity<List<StatistiquesResponseDTO>> getStatistiquesByMatchId(@PathVariable Long matchId) {
        return ResponseEntity.ok(statistiquesService.getStatistiquesByMatchId(matchId));
    }

    @PostMapping
    @Operation(summary = "Créer des statistiques pour un match")
    public ResponseEntity<StatistiquesResponseDTO> createStatistiques(@Valid @RequestBody StatistiquesRequestDTO statistiquesRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(statistiquesService.createStatistiques(statistiquesRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier des statistiques")
    public ResponseEntity<StatistiquesResponseDTO> updateStatistiques(@PathVariable Long id, @Valid @RequestBody StatistiquesRequestDTO statistiquesRequestDTO) {
        return ResponseEntity.ok(statistiquesService.updateStatistiques(id, statistiquesRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer des statistiques")
    public ResponseEntity<Void> deleteStatistiques(@PathVariable Long id) {
        statistiquesService.deleteStatistiques(id);
        return ResponseEntity.noContent().build();
    }
}