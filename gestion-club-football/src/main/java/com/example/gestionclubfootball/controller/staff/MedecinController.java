package com.example.gestionclubfootball.controller.staff;

import com.example.gestionclubfootball.dto.joueur.JoueurResponseDTO;
import com.example.gestionclubfootball.dto.staff.MedecinRequestDTO;
import com.example.gestionclubfootball.dto.staff.MedecinResponseDTO;
import com.example.gestionclubfootball.service.staff.MedecinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medecins")
@RequiredArgsConstructor
@Tag(name = "Medecins", description = "Gestion des médecins")
public class MedecinController {

    private final MedecinService medecinService;

    @GetMapping
    @Operation(summary = "Récupérer tous les médecins")
    public ResponseEntity<List<MedecinResponseDTO>> getAllMedecins() {
        return ResponseEntity.ok(medecinService.getAllMedecins());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un médecin par son id")
    public ResponseEntity<MedecinResponseDTO> getMedecinById(@PathVariable Long id) {
        return ResponseEntity.ok(medecinService.getMedecinById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau médecin")
    public ResponseEntity<MedecinResponseDTO> createMedecin(@Valid @RequestBody MedecinRequestDTO medecinRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medecinService.createMedecin(medecinRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un médecin")
    public ResponseEntity<MedecinResponseDTO> updateMedecin(@PathVariable Long id, @Valid @RequestBody MedecinRequestDTO medecinRequestDTO) {
        return ResponseEntity.ok(medecinService.updateMedecin(id, medecinRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un médecin")
    public ResponseEntity<Void> deleteMedecin(@PathVariable Long id) {
        medecinService.deleteMedecin(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/equipe/{equipeId}")
    @Operation(summary = "Récupérer les médecins d'une équipe")
    public ResponseEntity<List<MedecinResponseDTO>> getMedecinsByEquipe(@PathVariable Long equipeId) {
        return ResponseEntity.ok(medecinService.getMedecinsByEquipe(equipeId));
    }

    @GetMapping("/{medecinId}/joueurs")
    @Operation(summary = "Récupérer les joueurs suivis par un médecin")
    public ResponseEntity<List<JoueurResponseDTO>> getJoueursByMedecin(@PathVariable Long medecinId) {
        return ResponseEntity.ok(medecinService.getJoueursByMedecin(medecinId));
    }
    @PostMapping("/{medecinId}/joueurs/{joueurId}")
    @Operation(summary = "Associer un joueur à un médecin")
    public ResponseEntity<MedecinResponseDTO> ajouterJoueur(@PathVariable Long medecinId, @PathVariable Long joueurId) {
        return ResponseEntity.ok(medecinService.ajouterJoueur(medecinId, joueurId));
    }

    @DeleteMapping("/{medecinId}/joueurs/{joueurId}")
    @Operation(summary = "Retirer un joueur d'un médecin")
    public ResponseEntity<MedecinResponseDTO> retirerJoueur(@PathVariable Long medecinId, @PathVariable Long joueurId) {
        return ResponseEntity.ok(medecinService.retirerJoueur(medecinId, joueurId));
    }
}