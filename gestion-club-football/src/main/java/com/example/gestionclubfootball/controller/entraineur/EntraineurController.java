package com.example.gestionclubfootball.controller.entraineur;

import com.example.gestionclubfootball.dto.entraineur.EntraineurRequestDTO;
import com.example.gestionclubfootball.dto.entraineur.EntraineurResponseDTO;
import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.match.MatchResponseDTO;
import com.example.gestionclubfootball.enums.staff.Specialite;
import com.example.gestionclubfootball.service.entraineur.EntraineurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entraineurs")
@RequiredArgsConstructor
@Tag(name = "Entraineurs", description = "Gestion des entraîneurs")
public class EntraineurController {

    private final EntraineurService entraineurService;

    @GetMapping
    @Operation(summary = "Récupérer tous les entraîneurs")
    public ResponseEntity<List<EntraineurResponseDTO>> getAllEntraineurs() {
        return ResponseEntity.ok(entraineurService.getAllEntraineurs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un entraîneur par son id")
    public ResponseEntity<EntraineurResponseDTO> getEntraineurById(@PathVariable Long id) {
        return ResponseEntity.ok(entraineurService.getEntraineurById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouvel entraîneur")
    public ResponseEntity<EntraineurResponseDTO> createEntraineur(@Valid @RequestBody EntraineurRequestDTO entraineurRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entraineurService.createEntraineur(entraineurRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un entraîneur")
    public ResponseEntity<EntraineurResponseDTO> updateEntraineur(@PathVariable Long id, @Valid @RequestBody EntraineurRequestDTO entraineurRequestDTO) {
        return ResponseEntity.ok(entraineurService.updateEntraineur(id, entraineurRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un entraîneur")
    public ResponseEntity<Void> deleteEntraineur(@PathVariable Long id) {
        entraineurService.deleteEntraineur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/equipe/{equipeId}")
    @Operation(summary = "Récupérer les entraîneurs d'une équipe")
    public ResponseEntity<List<EntraineurResponseDTO>> getEntraineursByEquipe(@PathVariable Long equipeId) {
        return ResponseEntity.ok(entraineurService.getEntraineursByEquipe(equipeId));
    }

    @GetMapping("/specialite/{specialite}")
    @Operation(summary = "Récupérer les entraîneurs par spécialité")
    public ResponseEntity<List<EntraineurResponseDTO>> getEntraineursBySpecialite(@PathVariable Specialite specialite) {
        return ResponseEntity.ok(entraineurService.getEntraineursBySpecialite(specialite));
    }

    @GetMapping("/{entraineurId}/joueurs")
    @Operation(summary = "Récupérer les joueurs d'un entraîneur")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursByEntraineur(@PathVariable Long entraineurId) {
        return ResponseEntity.ok(entraineurService.getJoueursByEntraineur(entraineurId));
    }

    @GetMapping("/{entraineurId}/matchs")
    @Operation(summary = "Récupérer les matchs d'un entraîneur")
    public ResponseEntity<List<MatchResponseDTO>> getMatchsByEntraineur(@PathVariable Long entraineurId) {
        return ResponseEntity.ok(entraineurService.getMatchsByEntraineur(entraineurId));
    }

    @PostMapping("/{entraineurId}/joueurs/{joueurId}")
    @Operation(summary = "Associer un joueur à un entraîneur")
    public ResponseEntity<EntraineurResponseDTO> ajouterJoueur(@PathVariable Long entraineurId, @PathVariable Long joueurId) {
        return ResponseEntity.ok(entraineurService.ajouterJoueur(entraineurId, joueurId));
    }

    @DeleteMapping("/{entraineurId}/joueurs/{joueurId}")
    @Operation(summary = "Retirer un joueur d'un entraîneur")
    public ResponseEntity<EntraineurResponseDTO> retirerJoueur(@PathVariable Long entraineurId, @PathVariable Long joueurId) {
        return ResponseEntity.ok(entraineurService.retirerJoueur(entraineurId, joueurId));
    }
}