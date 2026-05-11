package com.example.gestionclubfootball.controller.joueur;

import com.example.gestionclubfootball.dto.joueur.JoueurRequestDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import com.example.gestionclubfootball.service.joueur.JoueurService;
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
@RequestMapping("/api/joueurs")
@RequiredArgsConstructor
@Tag(name = "Joueurs", description = "Gestion des joueurs")
public class JoueurController {

    private final JoueurService joueurService;

    @GetMapping
    @Operation(summary = "Récupérer tous les joueurs avec pagination et tri")
    public ResponseEntity<Page<JoueurResponseDTO>> getAllJoueurs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(joueurService.getAllJoueurs(page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un joueur par son id")
    public ResponseEntity<JoueurResponseDTO> getJoueurById(@PathVariable Long id) {
        return ResponseEntity.ok(joueurService.getJoueurById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau joueur")
    public ResponseEntity<JoueurResponseDTO> createJoueur(@Valid @RequestBody JoueurRequestDTO joueurRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(joueurService.createJoueur(joueurRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un joueur")
    public ResponseEntity<JoueurResponseDTO> updateJoueur(@PathVariable Long id, @Valid @RequestBody JoueurRequestDTO joueurRequestDTO) {
        return ResponseEntity.ok(joueurService.updateJoueur(id, joueurRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un joueur")
    public ResponseEntity<Void> deleteJoueur(@PathVariable Long id) {
        joueurService.deleteJoueur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/poste/{poste}")
    @Operation(summary = "Récupérer les joueurs par poste")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursByPoste(@PathVariable Poste poste) {
        return ResponseEntity.ok(joueurService.getJoueursByPoste(poste));
    }

    @GetMapping("/situation/{situation}")
    @Operation(summary = "Récupérer les joueurs par situation")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursBySituation(@PathVariable Situation situation) {
        return ResponseEntity.ok(joueurService.getJoueursBySituation(situation));
    }       

    @GetMapping("/equipe/{equipeId}")
    @Operation(summary = "Récupérer les joueurs d'une équipe")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursByEquipe(@PathVariable Long equipeId) {
        return ResponseEntity.ok(joueurService.getJoueursByEquipe(equipeId));
    }

    @GetMapping("/blesses")
    @Operation(summary = "Récupérer les joueurs blessés")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursBlesses() {
        return ResponseEntity.ok(joueurService.getJoueursBlesses());
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche avancée des joueurs")
    public ResponseEntity<Page<JoueurResponseDTO>> searchJoueurs(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) Poste poste,
            @RequestParam(required = false) Situation situation,
            @RequestParam(required = false) Long equipeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(joueurService.searchJoueurs(
                nom, poste, situation, equipeId, page, size, sortBy, sortDir));
    }
}