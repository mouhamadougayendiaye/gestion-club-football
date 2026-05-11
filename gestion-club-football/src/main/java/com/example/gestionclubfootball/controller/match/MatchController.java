package com.example.gestionclubfootball.controller.match;

import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.match.MatchRequestDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import com.example.gestionclubfootball.service.match.MatchService;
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
@RequestMapping("/api/matchs")
@RequiredArgsConstructor
@Tag(name = "Matchs", description = "Gestion des matchs")
public class MatchController {

    private final MatchService matchService;

    @GetMapping
    @Operation(summary = "Récupérer tous les matchs")
    public ResponseEntity<List<MatchResponseDTO>> getAllMatchs() {
        return ResponseEntity.ok(matchService.getAllMatchs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un match par son id")
    public ResponseEntity<MatchResponseDTO> getMatchById(@PathVariable Long id) {
        return ResponseEntity.ok(matchService.getMatchById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau match")
    public ResponseEntity<MatchResponseDTO> createMatch(@Valid @RequestBody MatchRequestDTO matchRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createMatch(matchRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un match")
    public ResponseEntity<MatchResponseDTO> updateMatch(@PathVariable Long id, @Valid @RequestBody MatchRequestDTO matchRequestDTO) {
        return ResponseEntity.ok(matchService.updateMatch(id, matchRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un match")
    public ResponseEntity<Void> deleteMatch(@PathVariable Long id) {
        matchService.deleteMatch(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statut/{statut}")
    @Operation(summary = "Récupérer les matchs par statut")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsByStatut(@PathVariable StatutMatch statut) {
        return ResponseEntity.ok(matchService.getMatchsByStatut(statut));
    }

    @GetMapping("/type/{typeMatch}")
    @Operation(summary = "Récupérer les matchs par type")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsByTypeMatch(@PathVariable TypeMatch typeMatch) {
        return ResponseEntity.ok(matchService.getMatchsByTypeMatch(typeMatch));
    }

    @GetMapping("/lieu/{lieu}")
    @Operation(summary = "Récupérer les matchs par lieu")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsByLieu(@PathVariable String lieu) {
        return ResponseEntity.ok(matchService.getMatchsByLieu(lieu));
    }

    @GetMapping("/date/{dateMatch}")
    @Operation(summary = "Récupérer les matchs par date")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateMatch) {
        return ResponseEntity.ok(matchService.getMatchsByDate(dateMatch));
    }

    @GetMapping("/a-venir")
    @Operation(summary = "Récupérer les matchs à venir")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsAVenir() {
        return ResponseEntity.ok(matchService.getMatchsAVenir());
    }

    @GetMapping("/passes")
    @Operation(summary = "Récupérer les matchs passés")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsPasses() {
        return ResponseEntity.ok(matchService.getMatchsPasses());
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Mettre à jour le statut d'un match")
    public ResponseEntity<MatchResponseDTO> updateStatutMatch(@PathVariable Long id, @RequestParam StatutMatch statut) {
        return ResponseEntity.ok(matchService.updateStatutMatch(id, statut));
    }

    @GetMapping("/{matchId}/joueurs")
    @Operation(summary = "Récupérer les joueurs d'un match")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursByMatch(@PathVariable Long matchId) {
        return ResponseEntity.ok(matchService.getJoueursByMatch(matchId));
    }

    @GetMapping("/{matchId}/equipes")
    @Operation(summary = "Récupérer les équipes d'un match")
    public ResponseEntity<List<EquipeResponseDTO>> getEquipesByMatch(@PathVariable Long matchId) {
        return ResponseEntity.ok(matchService.getEquipesByMatch(matchId));
    }

    @PostMapping("/{matchId}/joueurs/{joueurId}")
    @Operation(summary = "Associer un joueur à un match")
    public ResponseEntity<MatchResponseDTO> ajouterJoueur(@PathVariable Long matchId, @PathVariable Long joueurId) {
        return ResponseEntity.ok(matchService.ajouterJoueur(matchId, joueurId));
    }

    @DeleteMapping("/{matchId}/joueurs/{joueurId}")
    @Operation(summary = "Retirer un joueur d'un match")
    public ResponseEntity<MatchResponseDTO> retirerJoueur(@PathVariable Long matchId, @PathVariable Long joueurId) {
        return ResponseEntity.ok(matchService.retirerJoueur(matchId, joueurId));
    }

    @PostMapping("/{matchId}/equipes/{equipeId}")
    @Operation(summary = "Associer une équipe à un match")
    public ResponseEntity<MatchResponseDTO> ajouterEquipe(@PathVariable Long matchId, @PathVariable Long equipeId) {
        return ResponseEntity.ok(matchService.ajouterEquipe(matchId, equipeId));
    }

    @DeleteMapping("/{matchId}/equipes/{equipeId}")
    @Operation(summary = "Retirer une équipe d'un match")
    public ResponseEntity<MatchResponseDTO> retirerEquipe(@PathVariable Long matchId, @PathVariable Long equipeId) {
        return ResponseEntity.ok(matchService.retirerEquipe(matchId, equipeId));
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche avancée des matchs")
    public ResponseEntity<Page<MatchResponseDTO>> searchMatchs(
            @RequestParam(required = false) String lieu,
            @RequestParam(required = false) StatutMatch statut,
            @RequestParam(required = false) TypeMatch typeMatch,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateMatch") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(matchService.searchMatchs(
                lieu, statut, typeMatch, dateDebut, dateFin, page, size, sortBy, sortDir));
    }
}