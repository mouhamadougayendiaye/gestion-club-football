package com.example.gestionclubfootball.controller.match;

import com.example.gestionclubfootball.dto.match.ScoreRequestDTO;
import com.example.gestionclubfootball.dto.match.ScoreResponseDTO;
import com.example.gestionclubfootball.service.match.ScoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
@Tag(name = "Scores", description = "Gestion des scores")
public class ScoreController {

    private final ScoreService scoreService;

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un score par son id")
    public ResponseEntity<ScoreResponseDTO> getScoreById(@PathVariable Long id) {
        return ResponseEntity.ok(scoreService.getScoreById(id));
    }

    @GetMapping("/match/{matchId}")
    @Operation(summary = "Récupérer le score d'un match")
    public ResponseEntity<ScoreResponseDTO> getScoreByMatchId(@PathVariable Long matchId) {
        return ResponseEntity.ok(scoreService.getScoreByMatchId(matchId));
    }

    @PostMapping
    @Operation(summary = "Créer un score pour un match")
    public ResponseEntity<ScoreResponseDTO> createScore(@Valid @RequestBody ScoreRequestDTO scoreRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(scoreService.createScore(scoreRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un score")
    public ResponseEntity<ScoreResponseDTO> updateScore(@PathVariable Long id, @Valid @RequestBody ScoreRequestDTO scoreRequestDTO) {
        return ResponseEntity.ok(scoreService.updateScore(id, scoreRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un score")
    public ResponseEntity<Void> deleteScore(@PathVariable Long id) {
        scoreService.deleteScore(id);
        return ResponseEntity.noContent().build();
    }
}