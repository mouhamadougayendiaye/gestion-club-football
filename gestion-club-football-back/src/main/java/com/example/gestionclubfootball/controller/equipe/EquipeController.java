package com.example.gestionclubfootball.controller.equipe;

import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeRequestDTO;
import com.example.gestionclubfootball.dto.equipe.EquipeResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import com.example.gestionclubfootball.service.equipe.EquipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipes")
@RequiredArgsConstructor
@Tag(name = "Equipes", description = "Gestion des équipes")
public class EquipeController {

    private final EquipeService equipeService;

    @GetMapping
    @Operation(summary = "Récupérer toutes les équipes")
    public ResponseEntity<List<EquipeResponseDTO>> getAllEquipes() {
        return ResponseEntity.ok(equipeService.getAllEquipes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une équipe par son id")
    public ResponseEntity<EquipeResponseDTO> getEquipeById(@PathVariable Long id) {
        return ResponseEntity.ok(equipeService.getEquipeById(id));
    }

    @PostMapping
    @Operation(summary = "Créer une nouvelle équipe")
    public ResponseEntity<EquipeResponseDTO> createEquipe(@Valid @RequestBody EquipeRequestDTO equipeRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipeService.createEquipe(equipeRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une équipe")
    public ResponseEntity<EquipeResponseDTO> updateEquipe(@PathVariable Long id, @Valid @RequestBody EquipeRequestDTO equipeRequestDTO) {
        return ResponseEntity.ok(equipeService.updateEquipe(id, equipeRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une équipe")
    public ResponseEntity<Void> deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Récupérer les équipes par catégorie")
    public ResponseEntity<List<EquipeResponseDTO>> getEquipesByCategorie(@PathVariable Categorie categorie) {
        return ResponseEntity.ok(equipeService.getEquipesByCategorie(categorie));
    }

    @GetMapping("/{equipeId}/joueurs")
    @Operation(summary = "Récupérer les joueurs d'une équipe")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursByEquipe(@PathVariable Long equipeId) {
        return ResponseEntity.ok(equipeService.getJoueursByEquipe(equipeId));
    }

    @GetMapping("/{equipeId}/entraineurs")
    @Operation(summary = "Récupérer les entraîneurs d'une équipe")
    public ResponseEntity<List<EntraineurResponseDTO>> getEntraineursByEquipe(@PathVariable Long equipeId) {
        return ResponseEntity.ok(equipeService.getEntraineursByEquipe(equipeId));
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche avancée des équipes")
    public ResponseEntity<Page<EquipeResponseDTO>> searchEquipes(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) Categorie categorie,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(equipeService.searchEquipes(
                nom, categorie, page, size, sortBy, sortDir));
    }
}