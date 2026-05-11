package com.example.gestionclubfootball.controller.staff;

import com.example.gestionclubfootball.dto.staff.AdministrateurRequestDTO;
import com.example.gestionclubfootball.dto.staff.AdministrateurResponseDTO;
import com.example.gestionclubfootball.service.staff.AdministrateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/administrateurs")
@RequiredArgsConstructor
@Tag(name = "Administrateurs", description = "Gestion des administrateurs")
public class AdministrateurController {

    private final AdministrateurService administrateurService;

    @GetMapping
    @Operation(summary = "Récupérer tous les administrateurs")
    public ResponseEntity<List<AdministrateurResponseDTO>> getAllAdministrateurs() {
        return ResponseEntity.ok(administrateurService.getAllAdministrateurs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un administrateur par son id")
    public ResponseEntity<AdministrateurResponseDTO> getAdministrateurById(@PathVariable Long id) {
        return ResponseEntity.ok(administrateurService.getAdministrateurById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouvel administrateur")
    public ResponseEntity<AdministrateurResponseDTO> createAdministrateur(@Valid @RequestBody AdministrateurRequestDTO administrateurRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(administrateurService.createAdministrateur(administrateurRequestDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un administrateur")
    public ResponseEntity<AdministrateurResponseDTO> updateAdministrateur(@PathVariable Long id, @Valid @RequestBody AdministrateurRequestDTO administrateurRequestDTO) {
        return ResponseEntity.ok(administrateurService.updateAdministrateur(id, administrateurRequestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un administrateur")
    public ResponseEntity<Void> deleteAdministrateur(@PathVariable Long id) {
        administrateurService.deleteAdministrateur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/equipe/{equipeId}")
    @Operation(summary = "Récupérer les administrateurs d'une équipe")
    public ResponseEntity<List<AdministrateurResponseDTO>> getAdministrateursByEquipe(@PathVariable Long equipeId) {
        return ResponseEntity.ok(administrateurService.getAdministrateursByEquipe(equipeId));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Récupérer les administrateurs par rôle")
    public ResponseEntity<List<AdministrateurResponseDTO>> getAdministrateursByRole(@PathVariable String role) {
        return ResponseEntity.ok(administrateurService.getAdministrateursByRole(role));
    }
}